package com.techstore.techstore_api.controller;

import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.dto.response.ProductResponse;
import com.techstore.techstore_api.model.FavoriteProduct;
import com.techstore.techstore_api.model.Product;
import com.techstore.techstore_api.model.ProductImage;
import com.techstore.techstore_api.model.ProductVariant;
import com.techstore.techstore_api.model.User;
import com.techstore.techstore_api.repository.FavoriteProductRepository;
import com.techstore.techstore_api.repository.ProductRepository;
import com.techstore.techstore_api.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Favoris clients :
 * - /top est public (section "Nos produits favoris" de la page d'accueil) ;
 * - le reste est authentifié et propre à chaque compte.
 */
@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteProductRepository favoriteRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /** Produits les plus favoris, pour la section d'accueil (aucune donnée fictive). */
    @GetMapping("/top")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> top(@RequestParam(defaultValue = "12") int limit) {
        List<Long> ids = favoriteRepository.findMostFavoritedProductIds().stream()
                .map(row -> (Long) row[0])
                .limit(Math.max(1, limit))
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.<List<ProductResponse>>builder()
                    .status("success").data(List.of())
                    .message("Aucun favori enregistré pour l'instant")
                    .timestamp(LocalDateTime.now()).build());
        }
        List<ProductResponse> products = productRepository.findAllById(ids).stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .sorted((a, b) -> Integer.compare(ids.indexOf(a.getId()), ids.indexOf(b.getId())))
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<ProductResponse>>builder()
                .status("success").data(products)
                .message("Produits favoris")
                .timestamp(LocalDateTime.now()).build());
    }

    /** Favoris du client connecté. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> myFavorites(Principal principal) {
        User user = requireUser(principal);
        List<ProductResponse> products = favoriteRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(FavoriteProduct::getProduct)
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<ProductResponse>>builder()
                .status("success").data(products)
                .message("Favoris du compte")
                .timestamp(LocalDateTime.now()).build());
    }

    /** Ajoute un favori (idempotent : aucun doublon possible). */
    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> add(@PathVariable Long productId, Principal principal) {
        User user = requireUser(principal);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable."));
        if (!favoriteRepository.existsByUserIdAndProductId(user.getId(), product.getId())) {
            favoriteRepository.save(FavoriteProduct.builder().user(user).product(product).build());
        }
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").message("Produit ajouté aux favoris")
                .timestamp(LocalDateTime.now()).build());
    }

    /** Retire un favori. */
    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> remove(@PathVariable Long productId, Principal principal) {
        User user = requireUser(principal);
        favoriteRepository.deleteByUserIdAndProductId(user.getId(), productId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").message("Produit retiré des favoris")
                .timestamp(LocalDateTime.now()).build());
    }

    /** Synchronise les favoris locaux d'un visiteur devenu client connecté. */
    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> sync(@RequestBody SyncRequest request, Principal principal) {
        User user = requireUser(principal);
        Set<Long> requested = request.getProductIds() == null ? Set.of() : new LinkedHashSet<>(request.getProductIds());
        if (!requested.isEmpty()) {
            List<Product> products = productRepository.findAllById(requested).stream()
                    .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                    .collect(Collectors.toList());
            products.forEach(p -> {
                if (!favoriteRepository.existsByUserIdAndProductId(user.getId(), p.getId())) {
                    favoriteRepository.save(FavoriteProduct.builder().user(user).product(p).build());
                }
            });
        }
        List<ProductResponse> merged = favoriteRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(FavoriteProduct::getProduct)
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<ProductResponse>>builder()
                .status("success").data(merged)
                .message("Favoris synchronisés")
                .timestamp(LocalDateTime.now()).build());
    }

    private User requireUser(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connectez-vous pour gérer vos favoris.");
        }
        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable."));
    }

    private ProductResponse toResponse(Product p) {
        List<com.techstore.techstore_api.dto.response.ProductImageResponse> images =
                (p.getImages() == null ? List.<ProductImage>of() : p.getImages()).stream()
                        .map(img -> com.techstore.techstore_api.dto.response.ProductImageResponse.builder()
                                .id(img.getId())
                                .url(img.getUrl())
                                .altText(img.getAltText())
                                .isPrimary(Boolean.TRUE.equals(img.getIsPrimary()))
                                .build())
                        .collect(Collectors.toList());

        List<com.techstore.techstore_api.dto.response.ProductVariantResponse> variants =
                (p.getVariants() == null ? List.<ProductVariant>of() : p.getVariants()).stream()
                        .map(v -> com.techstore.techstore_api.dto.response.ProductVariantResponse.builder()
                                .id(v.getId())
                                .skuVariant(v.getSkuVariant())
                                .price(v.getPrice())
                                .stockQty(v.getStockQty())
                                .build())
                        .collect(Collectors.toList());

        return ProductResponse.builder()
                .id(p.getId())
                .sku(p.getSku())
                .name(p.getName())
                .slug(p.getSlug())
                .description(p.getDescription())
                .brand(p.getBrand())
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .basePrice(p.getBasePrice())
                .discountPrice(p.getDiscountPrice())
                .ratingAvg(p.getRatingAvg())
                .stockQty(p.getStockQty())
                .isActive(p.getIsActive())
                .images(images)
                .variants(variants)
                .build();
    }

    @Data
    public static class SyncRequest {
        private List<Long> productIds;
    }
}
