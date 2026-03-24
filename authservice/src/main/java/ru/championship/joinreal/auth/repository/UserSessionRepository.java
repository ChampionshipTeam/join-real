package ru.championship.joinreal.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.auth.entity.UserSession;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, String> {
    Optional<UserSession> findByRefreshToken(String refreshToken);
}
