package com.techstore.techstore_api.repository;

import com.techstore.techstore_api.model.SocialAccount;
import com.techstore.techstore_api.model.SocialPlatform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {
    List<SocialAccount> findByPlatform(SocialPlatform platform);
    Optional<SocialAccount> findByPlatformAndExternalId(SocialPlatform platform, String externalId);
    List<SocialAccount> findAll();
}
