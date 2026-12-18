package com.techstore.techstore_api.model;

/**
 * Plateformes sociales supportées par le module de publication.
 *
 * autoPublish = la plateforme propose une API officielle qui permet au backend
 * de publier réellement en notre nom. Les autres plateformes sont en
 * "publication assistée" : le module prépare le contenu mais n'envoie rien,
 * et le dit clairement.
 */
public enum SocialPlatform {
    FACEBOOK(
            "Facebook",
            true,
            "Publication automatique sur une Page Facebook via l'API Pages officielle de Meta (permission pages_manage_posts)."),
    INSTAGRAM(
            "Instagram",
            true,
            "Publication automatique d'images sur un compte Instagram professionnel via l'Instagram Platform (content publishing, 50 publications / 24 h)."),
    TIKTOK(
            "TikTok",
            false,
            "La Content Posting API de TikTok existe, mais tant que l'application n'est pas auditée par TikTok, toute publication reste privée (SELF_ONLY). Publication assistée jusqu'à l'audit."),
    WHATSAPP_STATUS(
            "Statut WhatsApp",
            false,
            "Aucune API officielle ne permet de publier un statut WhatsApp. Le module prépare le texte et l'image ; la mise en statut se fait depuis l'application WhatsApp (publication assistée)."),
    MESSENGER(
            "Messenger",
            false,
            "Messenger n'est pas une surface de publication publique. L'API Messenger gère des messages privés soumis à des fenêtres/labels. Publication assistée uniquement.");

    private final String label;
    private final boolean autoPublish;
    private final String capability;

    SocialPlatform(String label, boolean autoPublish, String capability) {
        this.label = label;
        this.autoPublish = autoPublish;
        this.capability = capability;
    }

    public String getLabel() { return label; }
    public boolean isAutoPublish() { return autoPublish; }
    public String getCapability() { return capability; }
}
