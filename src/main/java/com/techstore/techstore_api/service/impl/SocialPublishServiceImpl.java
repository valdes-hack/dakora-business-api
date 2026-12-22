package com.techstore.techstore_api.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techstore.techstore_api.dto.request.SocialPublishRequest;
import com.techstore.techstore_api.dto.response.SocialAccountStatusResponse;
import com.techstore.techstore_api.dto.response.SocialConnectionTestResponse;
import com.techstore.techstore_api.dto.response.SocialPostResponse;
import com.techstore.techstore_api.model.Product;
import com.techstore.techstore_api.model.ProductImage;
import com.techstore.techstore_api.model.SocialAccount;
import com.techstore.techstore_api.model.SocialPlatform;
import com.techstore.techstore_api.model.SocialPost;
import com.techstore.techstore_api.model.SocialPostResult;
import com.techstore.techstore_api.repository.ProductRepository;
import com.techstore.techstore_api.repository.SocialAccountRepository;
import com.techstore.techstore_api.repository.SocialPostRepository;
import com.techstore.techstore_api.repository.SocialPostResultRepository;
import com.techstore.techstore_api.service.SocialPublishService;
import com.techstore.techstore_api.util.SocialTokenCipher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Implémentation du module de publication multiréseaux.
 *
 * Règle d'honnêteté : une plateforme n'est marquée PUBLISHED que si son API
 * a confirmé la création du contenu. TikTok (audit en attente), le statut
 * WhatsApp et Messenger n'ont pas d'API de publication publique utilisable :
 * ils produisent un résultat NOT_SUPPORTED avec la marche assistée à suivre.
 */
@Service
@RequiredArgsConstructor
public class SocialPublishServiceImpl implements SocialPublishService {

    private static final String GRAPH = "https://graph.facebook.com/v21.0";
    private static final String META_SCOPES = "pages_show_list,pages_manage_posts,pages_read_engagement,business_management,instagram_basic,instagram_content_publish";
    private static final String TIKTOK_SCOPES = "user.info.basic,video.publish,video.upload";
    private static final String MANUAL_PREFIX = "MANUAL:";

    private final SocialAccountRepository accountRepository;
    private final SocialPostRepository postRepository;
    private final SocialPostResultRepository resultRepository;
    private final ProductRepository productRepository;
    private final SocialTokenCipher tokenCipher;

    @Value("${META_APP_ID:}") private String metaAppId;
    @Value("${META_APP_SECRET:}") private String metaAppSecret;
    @Value("${META_REDIRECT_URI:}") private String metaRedirectUri;
    @Value("${TIKTOK_CLIENT_KEY:}") private String tiktokClientKey;
    @Value("${TIKTOK_CLIENT_SECRET:}") private String tiktokClientSecret;
    @Value("${TIKTOK_REDIRECT_URI:}") private String tiktokRedirectUri;
    @Value("${APP_PUBLIC_BASE_URL:}") private String appPublicBaseUrl;
    @Value("${FRONTEND_BASE_URL:https://techelectronique-frond-end.vercel.app}") private String frontendBaseUrl;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newHttpClient();

    // Derniers résultats de test de connexion, par plateforme (affichés dans l'admin)
    private final java.util.Map<String, String> lastTestMessage = new java.util.HashMap<>();
    private final java.util.Map<String, List<String>> lastTestMissingPerms = new java.util.HashMap<>();
    private final java.util.Map<String, LocalDateTime> lastTestAt = new java.util.HashMap<>();

    // ───────────────────────── ÉTAT DES PLATEFORMES ─────────────────────────

    @Override
    public List<SocialAccountStatusResponse> getAccountStatuses() {
        List<SocialAccountStatusResponse> out = new ArrayList<>();
        for (SocialPlatform p : SocialPlatform.values()) {
            boolean metaCreds = isNotBlank(metaAppId) && isNotBlank(metaAppSecret);
            boolean tiktokCreds = isNotBlank(tiktokClientKey) && isNotBlank(tiktokClientSecret);

            boolean configReady = true;
            List<String> missing = new ArrayList<>();
            if (p == SocialPlatform.FACEBOOK || p == SocialPlatform.INSTAGRAM) {
                configReady = metaCreds && isNotBlank(metaRedirectUri);
                if (isBlank(metaAppId)) missing.add("META_APP_ID");
                if (isBlank(metaAppSecret)) missing.add("META_APP_SECRET");
                if (isBlank(metaRedirectUri)) missing.add("META_REDIRECT_URI");
            } else if (p == SocialPlatform.TIKTOK) {
                configReady = tiktokCreds;
                if (isBlank(tiktokClientKey)) missing.add("TIKTOK_CLIENT_KEY");
                if (isBlank(tiktokClientSecret)) missing.add("TIKTOK_CLIENT_SECRET");
                if (isBlank(tiktokRedirectUri)) missing.add("TIKTOK_REDIRECT_URI");
            }

            SocialAccount account = accountRepository.findByPlatform(p).stream().findFirst().orElse(null);
            boolean isManual = isManualAccount(account);
            if (account != null) {
                configReady = true;
                missing = List.of();
            }

            out.add(SocialAccountStatusResponse.builder()
                    .platform(p.name())
                    .label(p.getLabel())
                    .autoPublish(p.isAutoPublish() && !isManual)
                    .connected(account != null)
                    .accountName(account != null ? account.getAccountName() : null)
                    .configReady(configReady)
                    .missingConfig(missing)
                    .capability(p.getCapability())
                    .statusMessage(lastTestMessage.get(p.name()))
                    .missingPermissions(lastTestMissingPerms.get(p.name()))
                    .lastCheckedAt(lastTestAt.containsKey(p.name()) ? lastTestAt.get(p.name()).toString() : (account != null && account.getLastCheckedAt() != null ? account.getLastCheckedAt().toString() : null))
                    .build());
        }
        return out;
    }

    @Override
    @Transactional
    public SocialAccountStatusResponse configureAccount(String platformName, String identifier) {
        SocialPlatform platform = parsePlatform(platformName);
        String clean = identifier != null ? identifier.trim() : "";
        if (clean.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    platform == SocialPlatform.WHATSAPP_STATUS
                            ? "Veuillez saisir le numéro de téléphone WhatsApp."
                            : "Veuillez saisir un numéro, un email ou un nom d'utilisateur.");
        }
        if (platform == SocialPlatform.WHATSAPP_STATUS) {
            String digits = clean.replaceAll("[^0-9]", "");
            if (digits.length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Numéro WhatsApp invalide : saisissez au moins 6 chiffres (ex : +237 686 66 92 22).");
            }
        }

        // Remplace l'éventuelle configuration précédente pour cette plateforme
        accountRepository.deleteAll(accountRepository.findByPlatform(platform));
        SocialAccount saved = accountRepository.save(SocialAccount.builder()
                .platform(platform)
                .externalId("manual:" + platform.name().toLowerCase(Locale.ROOT))
                .accountName(clean)
                .accessTokenEnc(tokenCipher.encrypt(MANUAL_PREFIX + clean))
                .lastCheckedAt(LocalDateTime.now())
                .build());

        String msg = "Compte configuré : " + saved.getAccountName() + ".";
        lastTestMessage.put(platform.name(), msg);
        lastTestMissingPerms.put(platform.name(), List.of());
        lastTestAt.put(platform.name(), LocalDateTime.now());

        return SocialAccountStatusResponse.builder()
                .platform(platform.name())
                .label(platform.getLabel())
                .autoPublish(false)
                .connected(true)
                .accountName(saved.getAccountName())
                .configReady(true)
                .missingConfig(List.of())
                .capability(platform.getCapability())
                .statusMessage(msg)
                .missingPermissions(List.of())
                .lastCheckedAt(saved.getLastCheckedAt().toString())
                .build();
    }

    // ───────────────────────── CONNEXION OAUTH ─────────────────────────

    @Override
    public String buildAuthorizeUrl(String platformName) {
        SocialPlatform platform = parsePlatform(platformName);
        if (platform == SocialPlatform.TIKTOK) {
            if (isBlank(tiktokClientKey) || isBlank(tiktokRedirectUri)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Configuration TikTok absente : renseignez TIKTOK_CLIENT_KEY, TIKTOK_CLIENT_SECRET et TIKTOK_REDIRECT_URI dans les variables Render.");
            }
            return "https://www.tiktok.com/v2/auth/authorize/?client_key=" + enc(tiktokClientKey)
                    + "&scope=" + enc(TIKTOK_SCOPES)
                    + "&response_type=code&redirect_uri=" + enc(tiktokRedirectUri);
        }
        if (platform != SocialPlatform.FACEBOOK && platform != SocialPlatform.INSTAGRAM) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    platform.getLabel() + " fonctionne en publication assistée : aucune connexion de compte n'est nécessaire.");
        }
        if (isBlank(metaAppId) || isBlank(metaRedirectUri)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Configuration Meta absente : créez une application Meta (App ID + secret), ajoutez META_APP_ID, META_APP_SECRET et META_REDIRECT_URI dans les variables Render.");
        }
        return "https://www.facebook.com/v21.0/dialog/oauth?client_id=" + enc(metaAppId)
                + "&redirect_uri=" + enc(metaRedirectUri)
                + "&scope=" + enc(META_SCOPES)
                + "&state=" + platform.name();
    }

    @Override
    @Transactional
    public String completeMetaOAuth(String code) throws Exception {
        if (isBlank(metaAppId) || isBlank(metaAppSecret)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Configuration Meta absente côté backend.");
        }
        String tokenUrl = GRAPH + "/oauth/access_token?client_id=" + enc(metaAppId)
                + "&client_secret=" + enc(metaAppSecret)
                + "&redirect_uri=" + enc(metaRedirectUri)
                + "&code=" + enc(code);
        JsonNode tokenNode = httpGet(tokenUrl);
        String userToken = text(tokenNode, "access_token");

        JsonNode accounts = httpGet(GRAPH + "/me/accounts?fields=id,name,access_token,instagram_business_account%7Bid,username%7D&limit=100&access_token=" + enc(userToken));

        int pages = 0;
        int instagrams = 0;
        for (JsonNode page : accounts.path("data")) {
            String pageId = text(page, "id");
            String pageName = text(page, "name");
            String pageToken = text(page, "access_token");
            upsertAccount(SocialPlatform.FACEBOOK, pageId, pageName, pageToken);
            pages++;

            JsonNode ig = page.path("instagram_business_account");
            if (ig.hasNonNull("id")) {
                upsertAccount(SocialPlatform.INSTAGRAM, text(ig, "id"),
                        ig.hasNonNull("username") ? text(ig, "username") : pageName, pageToken);
                instagrams++;
            }
        }
        return pages + " Page(s) Facebook " + (pages > 0 ? "connectée(s)" : "trouvée(s) (aucune accessible : vérifiez les rôles du compte)")
                + " · " + instagrams + " compte(s) Instagram professionnel connecté(s).";
    }

    private void upsertAccount(SocialPlatform platform, String externalId, String name, String rawToken) {
        SocialAccount account = accountRepository
                .findByPlatformAndExternalId(platform, externalId)
                .orElse(SocialAccount.builder().platform(platform).externalId(externalId).build());
        account.setAccountName(name);
        account.setAccessTokenEnc(tokenCipher.encrypt(rawToken));
        account.setLastCheckedAt(LocalDateTime.now());
        accountRepository.save(account);
    }

    // ───────────────────────── PUBLICATION ─────────────────────────

    @Override
    @Transactional
    public SocialPostResponse publish(SocialPublishRequest request) {
        if (request.getPlatforms() == null || request.getPlatforms().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sélectionnez au moins une plateforme.");
        }
        if (request.getProductIds() == null || request.getProductIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sélectionnez au moins un produit.");
        }

        List<Product> products = productRepository.findAllById(request.getProductIds());
        if (products.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucun produit valide sélectionné.");
        }

        SocialPost post = SocialPost.builder().build();
        post.setProductIds(new ArrayList<>(request.getProductIds()));
        post.setPlatforms(request.getPlatforms().stream().map(this::parsePlatform).collect(Collectors.toList()));
        post.setDescription(request.getDescription());
        post.setHashtags(request.getHashtags());
        post.setCallToAction(request.getCallToAction());
        post = postRepository.save(post);

        for (SocialPlatform platform : post.getPlatforms()) {
            post.getResults().add(runPlatform(platform, post, products, request));
        }
        post = postRepository.save(post);
        return mapResponse(post);
    }

    @Override
    @Transactional
    public SocialPostResponse retry(Long postId) {
        SocialPost post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Publication introuvable."));

        List<SocialPlatform> alreadyPublished = post.getResults().stream()
                .filter(r -> r.getStatus() == SocialPostResult.Status.PUBLISHED)
                .map(SocialPostResult::getPlatform)
                .collect(Collectors.toList());

        List<Product> products = productRepository.findAllById(post.getProductIds());

        // On relance uniquement les plateformes non publiées ; on remplace leur ancien résultat
        post.getResults().removeIf(r -> r.getStatus() != SocialPostResult.Status.PUBLISHED
                && !alreadyPublished.contains(r.getPlatform()));

        for (SocialPlatform platform : post.getPlatforms()) {
            if (alreadyPublished.contains(platform)) continue;
            post.getResults().add(runPlatform(platform, post, products, null));
        }
        post = postRepository.save(post);
        return mapResponse(post);
    }

    private SocialPostResult runPlatform(SocialPlatform platform, SocialPost post, List<Product> products, SocialPublishRequest request) {
        SocialPostResult.SocialPostResultBuilder builder = SocialPostResult.builder()
                .post(post).platform(platform);

        String override = null;
        if (request != null && request.getPlatformOverrides() != null) {
            String candidate = request.getPlatformOverrides().get(platform.name());
            if (candidate != null && !candidate.isBlank()) override = candidate.trim();
        }

        try {
            SocialAccount account = accountRepository.findByPlatform(platform).stream().findFirst().orElse(null);
            switch (platform) {
                case FACEBOOK -> {
                    if (isManualAccount(account)) {
                        return builder.status(SocialPostResult.Status.NOT_SUPPORTED)
                                .message("Compte configuré (" + account.getAccountName() + ") : utilisez le bouton Copier & ouvrir ci-dessous.")
                                .build();
                    }
                    String text = override != null ? override : buildFacebookText(post, products, request);
                    String link = productLink(products, request);
                    String url = publishToFacebook(text, firstImageUrl(products), link);
                    return builder.status(SocialPostResult.Status.PUBLISHED).postUrl(url).build();
                }
                case INSTAGRAM -> {
                    if (isManualAccount(account)) {
                        return builder.status(SocialPostResult.Status.NOT_SUPPORTED)
                                .message("Compte configuré (" + account.getAccountName() + ") : utilisez le bouton Copier & ouvrir ci-dessous.")
                                .build();
                    }
                    String caption = override != null ? override : buildInstagramCaption(post, products, request);
                    String url = publishToInstagram(caption, firstImageUrl(products));
                    return builder.status(SocialPostResult.Status.PUBLISHED).postUrl(url).build();
                }
                default -> {
                    String msg = account != null
                            ? "Prêt pour " + account.getAccountName() + " : utilisez le bouton Copier & ouvrir ci-dessous."
                            : platform.getCapability();
                    return builder.status(SocialPostResult.Status.NOT_SUPPORTED)
                            .message(msg)
                            .build();
                }
            }
        } catch (Exception e) {
            return builder.status(SocialPostResult.Status.FAILED)
                    .message(e.getMessage() != null ? e.getMessage() : "Erreur inconnue pendant la publication.")
                    .build();
        }
    }

    private String publishToFacebook(String message, String imageUrl, String link) throws Exception {
        SocialAccount page = requireAccount(SocialPlatform.FACEBOOK);
        String token = tokenCipher.decrypt(page.getAccessTokenEnc());

        JsonNode node;
        if (imageUrl != null) {
            node = httpPostForm(GRAPH + "/" + page.getExternalId() + "/photos",
                    "url", imageUrl, "caption", message, "access_token", token);
        } else {
            node = httpPostForm(GRAPH + "/" + page.getExternalId() + "/feed",
                    "message", message, "link", link, "access_token", token);
        }
        String postId = node.hasNonNull("post_id") ? node.get("post_id").asText() : node.path("id").asText(null);
        if (isBlank(postId)) {
            throw new IllegalStateException("Facebook n'a pas confirmé la publication.");
        }
        return "https://www.facebook.com/" + postId;
    }

    private String publishToInstagram(String caption, String imageUrl) throws Exception {
        if (imageUrl == null) {
            throw new IllegalStateException("Instagram exige une image publique : le produit sélectionné n'en a pas.");
        }
        SocialAccount ig = requireAccount(SocialPlatform.INSTAGRAM);
        String token = tokenCipher.decrypt(ig.getAccessTokenEnc());

        JsonNode container = httpPostForm(GRAPH + "/" + ig.getExternalId() + "/media",
                "image_url", imageUrl, "caption", caption, "access_token", token);
        String creationId = container.path("id").asText(null);
        if (isBlank(creationId)) {
            throw new IllegalStateException("Instagram n'a pas accepté le média (vérifiez que l'URL de l'image est publique).");
        }

        // Le conteneur doit passer à FINISHED avant la publication
        for (int i = 0; i < 6; i++) {
            JsonNode status = httpGet(GRAPH + "/" + creationId + "?fields=status_code&access_token=" + enc(token));
            String code = status.path("status_code").asText("");
            if ("FINISHED".equals(code)) break;
            if ("ERROR".equals(code)) throw new IllegalStateException("Instagram a rejeté le média (conteneur en erreur).");
            Thread.sleep(2000L);
        }

        JsonNode published = httpPostForm(GRAPH + "/" + ig.getExternalId() + "/media_publish",
                "creation_id", creationId, "access_token", token);
        String mediaId = published.path("id").asText(null);
        if (isBlank(mediaId)) {
            throw new IllegalStateException("Instagram n'a pas confirmé la publication.");
        }
        return "https://www.instagram.com/p/" + mediaId + "/";
    }

    // ───────────────────────── HISTORIQUE ─────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<SocialPostResponse> getHistory(String platform, String status, String from, String to) {
        List<SocialPost> posts = postRepository.findAllByOrderByCreatedAtDesc();

        LocalDateTime fromDate = parseDate(from, true);
        LocalDateTime toDate = parseDate(to, false);

        return posts.stream()
                .filter(p -> fromDate == null || (p.getCreatedAt() != null && !p.getCreatedAt().isBefore(fromDate)))
                .filter(p -> toDate == null || (p.getCreatedAt() != null && !p.getCreatedAt().isAfter(toDate)))
                .filter(p -> platform == null || platform.isBlank()
                        || p.getPlatforms().stream().anyMatch(x -> x.name().equalsIgnoreCase(platform)))
                .filter(p -> status == null || status.isBlank()
                        || p.getResults().stream().anyMatch(r -> r.getStatus().name().equalsIgnoreCase(status)))
                .map(this::mapResponse)
                .collect(Collectors.toList());
    }

    private LocalDateTime parseDate(String value, boolean start) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDateTime.parse(value + (start ? "T00:00:00" : "T23:59:59"));
        } catch (Exception e) {
            return null;
        }
    }

    // ───────────────────────── CONTENU ─────────────────────────

    private String buildFacebookText(SocialPost post, List<Product> products, SocialPublishRequest request) {
        StringBuilder sb = new StringBuilder(nullToEmpty(post.getDescription())).append("\n\n");
        for (Product p : products) {
            sb.append("• ").append(p.getName())
              .append(" — ").append(priceLine(p, request))
              .append(" (réf. ").append(p.getSku() != null ? p.getSku() : p.getId()).append(")\n");
        }
        if (request != null && isNotBlank(request.getPromoPrice())) {
            sb.append("\nOffre spéciale : ").append(request.getPromoPrice()).append("\n");
        }
        if (isNotBlank(post.getCallToAction())) sb.append("\n").append(post.getCallToAction());
        if (isNotBlank(post.getHashtags())) sb.append("\n\n").append(post.getHashtags());
        return sb.length() > 4000 ? sb.substring(0, 3997) + "..." : sb.toString();
    }

    private String buildInstagramCaption(SocialPost post, List<Product> products, SocialPublishRequest request) {
        StringBuilder sb = new StringBuilder(nullToEmpty(post.getDescription())).append("\n\n");
        for (Product p : products) {
            sb.append("• ").append(p.getName())
              .append(" — ").append(priceLine(p, request))
              .append("\n");
        }
        if (request != null && isNotBlank(request.getPromoPrice())) {
            sb.append("\nOffre spéciale : ").append(request.getPromoPrice()).append("\n");
        }
        if (isNotBlank(post.getCallToAction())) sb.append("\n").append(post.getCallToAction());
        if (isNotBlank(post.getHashtags())) sb.append("\n").append(post.getHashtags());
        String caption = sb.length() > 2000 ? sb.substring(0, 1997) + "..." : sb.toString();
        return caption;
    }

    private String priceLine(Product p, SocialPublishRequest request) {
        if (request != null && isNotBlank(request.getPromoPrice())) {
            return request.getPromoPrice();
        }
        return formatPrice(p.getDiscountPrice() != null ? p.getDiscountPrice() : p.getBasePrice());
    }

    private String productLink(List<Product> products, SocialPublishRequest request) {
        if (request != null && isNotBlank(request.getProductLink())) {
            return request.getProductLink();
        }
        Product first = products.get(0);
        return frontendBaseUrl + "/product/" + first.getSlug();
    }

    private String firstImageUrl(List<Product> products) {
        for (Product p : products) {
            for (ProductImage img : p.getImages() != null ? p.getImages() : List.<ProductImage>of()) {
                if (isNotBlank(img.getUrl())) {
                    return absoluteUrl(img.getUrl());
                }
            }
        }
        return null;
    }

    private String absoluteUrl(String url) {
        if (url.startsWith("http://") || url.startsWith("https://")) return url;
        String base = isNotBlank(appPublicBaseUrl) ? appPublicBaseUrl : "";
        return base.endsWith("/") ? base + url.substring(1) : base + url;
    }

    private String formatPrice(java.math.BigDecimal price) {
        if (price == null) return "prix sur demande";
        return price.toPlainString() + " F";
    }

    // ───────────────────────── HTTP ─────────────────────────

    private JsonNode httpGet(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode node = mapper.readTree(response.body());
        ensureNoGraphError(node);
        return node;
    }

    private JsonNode httpPostForm(String url, String... kv) throws Exception {
        StringBuilder body = new StringBuilder();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            if (body.length() > 0) body.append('&');
            body.append(enc(kv[i])).append('=').append(enc(kv[i + 1]));
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode node = mapper.readTree(response.body());
        ensureNoGraphError(node);
        return node;
    }

    private void ensureNoGraphError(JsonNode node) {
        JsonNode error = node.path("error");
        if (!error.isMissingNode() && !error.isNull()) {
            String message = error.path("message").asText("Erreur Graph API");
            throw new IllegalStateException(message);
        }
    }

    // ───────────────────────── UTILITAIRES ─────────────────────────

    private SocialAccount requireAccount(SocialPlatform platform) {
        return accountRepository.findByPlatform(platform).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Aucun compte " + platform.getLabel() + " connecté : connectez-le depuis l'onglet Publication automatique."));
    }

    // ── Test réel de connexion (validé auprès de la plateforme) ─────────────

    @Override
    @Transactional
    public SocialConnectionTestResponse testConnection(String platformName) {
        SocialPlatform platform = parsePlatform(platformName);
        SocialAccount account = accountRepository.findByPlatform(platform).stream().findFirst().orElse(null);

        String missingAccountMsg = "Aucun compte " + platform.getLabel() + " configuré : cliquez sur Configurer pour saisir votre identifiant.";
        if (account == null) {
            lastTestMessage.put(platform.name(), missingAccountMsg);
            lastTestMissingPerms.put(platform.name(), List.of());
            lastTestAt.put(platform.name(), LocalDateTime.now());
            return SocialConnectionTestResponse.builder()
                    .platform(platform.name()).ok(false).message(missingAccountMsg).missingPermissions(List.of()).build();
        }

        if (isManualAccount(account)) {
            String ident = account.getAccountName() != null ? account.getAccountName().trim() : "";
            boolean valid = !ident.isEmpty() && (platform != SocialPlatform.WHATSAPP_STATUS || ident.replaceAll("[^0-9]", "").length() >= 6);
            account.setLastCheckedAt(LocalDateTime.now());
            accountRepository.save(account);
            String msg = valid
                    ? "Connexion valide : " + ident + " est configuré et prêt pour la publication."
                    : "Identifiant invalide pour " + platform.getLabel() + ".";
            lastTestMessage.put(platform.name(), msg);
            lastTestMissingPerms.put(platform.name(), List.of());
            lastTestAt.put(platform.name(), LocalDateTime.now());
            return SocialConnectionTestResponse.builder()
                    .platform(platform.name()).ok(valid).message(msg).missingPermissions(List.of()).build();
        }

        if (platform != SocialPlatform.FACEBOOK && platform != SocialPlatform.INSTAGRAM) {
            String msg = platform.getLabel() + " fonctionne en publication assistée : aucun jeton à tester.";
            lastTestMessage.put(platform.name(), msg);
            lastTestMissingPerms.put(platform.name(), List.of());
            lastTestAt.put(platform.name(), LocalDateTime.now());
            return SocialConnectionTestResponse.builder()
                    .platform(platform.name()).ok(false).message(msg).missingPermissions(List.of()).build();
        }

        List<String> required = platform == SocialPlatform.FACEBOOK
                ? List.of("pages_manage_posts", "pages_show_list", "pages_read_engagement")
                : List.of("instagram_content_publish", "instagram_basic", "pages_show_list");

        try {
            String token = tokenCipher.decrypt(account.getAccessTokenEnc());
            JsonNode me = httpGet(GRAPH + "/" + account.getExternalId() + "?fields=id,name&access_token=" + enc(token));
            String name = text(me, "name") != null ? text(me, "name") : account.getAccountName();

            List<String> granted = new ArrayList<>();
            try {
                JsonNode perms = httpGet(GRAPH + "/me/permissions?access_token=" + enc(token));
                perms.path("data").forEach(n -> granted.add(n.path("permission").asText("")));
            } catch (Exception ignored) {
                // Certains jetons de Page n'exposent pas /me/permissions : pas bloquant
            }
            List<String> missing = required.stream().filter(r -> !granted.contains(r)).collect(Collectors.toList());

            account.setLastCheckedAt(LocalDateTime.now());
            accountRepository.save(account);

            String msg = "Connexion valide : " + name + "."
                    + (missing.isEmpty() ? " Toutes les autorisations requises sont accordées."
                                          : " Autorisations manquantes : " + String.join(", ", missing) + ".");
            lastTestMessage.put(platform.name(), msg);
            lastTestMissingPerms.put(platform.name(), missing);
            lastTestAt.put(platform.name(), LocalDateTime.now());
            return SocialConnectionTestResponse.builder()
                    .platform(platform.name()).ok(true).message(msg).missingPermissions(missing).build();
        } catch (Exception e) {
            String msg = "Connexion refusée par la plateforme : "
                    + (e.getMessage() != null ? e.getMessage() : "jeton invalide ou expiré. Reconnectez le compte.");
            lastTestMessage.put(platform.name(), msg);
            lastTestMissingPerms.put(platform.name(), List.of());
            lastTestAt.put(platform.name(), LocalDateTime.now());
            return SocialConnectionTestResponse.builder()
                    .platform(platform.name()).ok(false).message(msg).missingPermissions(List.of()).build();
        }
    }

    @Override
    @Transactional
    public void disconnect(String platformName) {
        SocialPlatform platform = parsePlatform(platformName);
        accountRepository.deleteAll(accountRepository.findByPlatform(platform));
        lastTestMessage.remove(platform.name());
        lastTestMissingPerms.remove(platform.name());
        lastTestAt.remove(platform.name());
    }

    private SocialPlatform parsePlatform(String name) {
        try {
            return SocialPlatform.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Plateforme inconnue : " + name);
        }
    }

    private SocialPostResponse mapResponse(SocialPost post) {
        return SocialPostResponse.builder()
                .id(post.getId())
                .createdAt(post.getCreatedAt())
                .description(post.getDescription())
                .hashtags(post.getHashtags())
                .callToAction(post.getCallToAction())
                .productIds(post.getProductIds())
                .platforms(post.getPlatforms().stream().map(Enum::name).collect(Collectors.toList()))
                .results(post.getResults().stream()
                        .map(r -> SocialPostResponse.ResultView.builder()
                                .platform(r.getPlatform().name())
                                .status(r.getStatus().name())
                                .postUrl(r.getPostUrl())
                                .message(r.getMessage())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private static String text(JsonNode node, String field) {
        return node.path(field).asText(null);
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private boolean isManualAccount(SocialAccount account) {
        if (account == null || isBlank(account.getAccessTokenEnc())) return false;
        if (account.getExternalId() != null && account.getExternalId().startsWith("manual:")) return true;
        try {
            return tokenCipher.decrypt(account.getAccessTokenEnc()).startsWith(MANUAL_PREFIX);
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
    private static boolean isNotBlank(String s) { return !isBlank(s); }
    private static String nullToEmpty(String s) { return s == null ? "" : s; }
}
