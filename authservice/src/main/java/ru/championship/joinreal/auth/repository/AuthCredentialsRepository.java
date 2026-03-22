package ru.championship.joinreal.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.auth.entity.AuthCredentials;

import java.util.Optional;

public interface AuthCredentialsRepository extends JpaRepository<AuthCredentials, Long> {
    Optional<AuthCredentials> findByEmail(String email);
    Optional<AuthCredentials> findByRefreshToken(String refreshToken);
}
