package com.techstore.techstore_api.repository;

import com.techstore.techstore_api.model.SocialPostResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SocialPostResultRepository extends JpaRepository<SocialPostResult, Long> {
    List<SocialPostResult> findByPostId(Long postId);
}
