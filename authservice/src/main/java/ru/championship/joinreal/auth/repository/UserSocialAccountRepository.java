package ru.championship.joinreal.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.auth.entity.UserSocialAccount;

import java.util.Optional;
import java.util.List;

public interface UserSocialAccountRepository extends JpaRepository<UserSocialAccount, Long> {
    Optional<UserSocialAccount> findByProviderAndExternalId(String provider, String externalId);
    Optional<UserSocialAccount> findByUserIdAndProvider(Long userId, String provider);
    List<UserSocialAccount> findAllByUserId(Long userId);
    long countByUserId(Long userId);
}
