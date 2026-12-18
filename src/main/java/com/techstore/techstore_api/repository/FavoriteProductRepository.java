package com.techstore.techstore_api.repository;

import com.techstore.techstore_api.model.FavoriteProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavoriteProductRepository extends JpaRepository<FavoriteProduct, Long> {

    List<FavoriteProduct> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

    long countByProductId(Long productId);

    /** Produits les plus mis en favoris (tous clients confondus) pour la page d'accueil. */
    @Query("SELECT f.product.id, COUNT(f) AS nb FROM FavoriteProduct f " +
           "WHERE f.product.isActive = true GROUP BY f.product.id ORDER BY nb DESC")
    List<Object[]> findMostFavoritedProductIds();
}
