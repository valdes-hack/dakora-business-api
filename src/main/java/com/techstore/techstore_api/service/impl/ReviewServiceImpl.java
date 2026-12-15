package com.techstore.techstore_api.service.impl;

import com.techstore.techstore_api.dto.request.ReviewRequest;
import com.techstore.techstore_api.model.*;
import com.techstore.techstore_api.repository.*;
import com.techstore.techstore_api.service.ReviewService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void ensureOrderIdNullable() {
        if (jdbcTemplate != null) {
            try {
                jdbcTemplate.execute("ALTER TABLE reviews MODIFY COLUMN order_id BIGINT NULL");
            } catch (Exception ignored) {
                // Déjà nullable ou table pas encore créée
            }
        }
    }

    @Override
    @Transactional
    public void addReview(ReviewRequest request, String userEmail) {
        if (request.getProductId() == null || request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produit et note (1 à 5) obligatoires.");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit non trouvé"));

        Order order = null;
        boolean verified = false;

        if (request.getOrderId() != null) {
            order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande non trouvée"));

            if (order.getUser() == null || !order.getUser().getId().equals(user.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Action interdite : vous n'êtes pas l'auteur de cette commande.");
            }

            boolean hasPurchased = order.getItems().stream()
                    .anyMatch(item -> item.getProduct() != null && item.getProduct().getId().equals(product.getId()));
            if (!hasPurchased) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vous n'avez pas acheté ce produit dans cette commande.");
            }

            if (reviewRepository.existsByUserIdAndOrderIdAndProductId(user.getId(), order.getId(), product.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vous avez déjà laissé un avis pour ce produit concernant cet achat.");
            }
            verified = true;
        } else {
            // Chercher automatiquement si l'utilisateur a déjà commandé ce produit
            List<Order> userOrders = orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
            order = userOrders.stream()
                    .filter(o -> o.getItems() != null && o.getItems().stream()
                            .anyMatch(item -> item.getProduct() != null && item.getProduct().getId().equals(product.getId())))
                    .findFirst()
                    .orElse(null);

            if (order != null) {
                if (reviewRepository.existsByUserIdAndOrderIdAndProductId(user.getId(), order.getId(), product.getId())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vous avez déjà laissé un avis pour ce produit.");
                }
                verified = true;
            } else if (reviewRepository.existsByUserIdAndProductId(user.getId(), product.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vous avez déjà laissé un avis pour ce produit.");
            }
        }

        Review review = Review.builder()
                .product(product)
                .user(user)
                .order(order)
                .rating(request.getRating())
                .title(request.getTitle())
                .body(request.getBody())
                .isVerified(verified)
                .build();

        reviewRepository.save(review);

        // Recalculer la note moyenne en toute sécurité (sans dépendre d'une procédure stockée absente)
        List<Review> productReviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(product.getId());
        double avg = productReviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(5.0);
        product.setRatingAvg(Math.round(avg * 10.0) / 10.0);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void addGuestReview(ReviewRequest request, String trackingToken) {
        // 1. Récupérer le produit et la commande
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
        
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        // 2. SÉCURITÉ : Vérifier le token
        if (order.getTrackingToken() == null || !order.getTrackingToken().equals(trackingToken)) {
            throw new RuntimeException("Action interdite : Token invalide pour cette commande.");
        }

        // 3. SÉCURITÉ : Vérifier si le produit était bien dans cette commande
        boolean hasPurchased = order.getItems().stream()
                .anyMatch(item -> item.getProduct().getId().equals(product.getId()));
        
        if (!hasPurchased) {
            throw new RuntimeException("Erreur : vous n'avez pas acheté ce produit dans cette commande.");
        }

        // 4. SÉCURITÉ : Un seul avis par produit et par commande
        // Pour les invités, le user est null ou l'id de l'invité. Mais on a user_id = order.getUser().getId() si guest?
        // Wait, for guest, user might be null, or user.isGuest = true.
        Long userId = order.getUser() != null ? order.getUser().getId() : null;
        if (userId != null) {
            if (reviewRepository.existsByUserIdAndOrderIdAndProductId(userId, order.getId(), product.getId())) {
                throw new RuntimeException("Vous avez déjà laissé un avis pour ce produit concernant cet achat.");
            }
        } else {
            // Need a way to check if guest already reviewed. If userId is null, we just check by orderId and productId.
            // Let's assume order.getUser() is created even for guests (as seen in OrderServiceImpl.java:53).
            // So userId is NEVER null in our hybrid logic.
            // Let's just use the order's user ID.
            if (reviewRepository.existsByUserIdAndOrderIdAndProductId(order.getUser().getId(), order.getId(), product.getId())) {
                throw new RuntimeException("Vous avez déjà laissé un avis pour ce produit concernant cet achat.");
            }
        }

        // 5. ENREGISTREMENT DE L'AVIS
        Review review = Review.builder()
                .product(product)
                .user(order.getUser()) // Le profil invité créé
                .order(order)
                .rating(request.getRating())
                .title(request.getTitle())
                .body(request.getBody())
                .isVerified(true)
                .build();
        
        reviewRepository.save(review);

        // 6. Recalculer la moyenne
        reviewRepository.updateProductAverageRating(product.getId());
    }
}