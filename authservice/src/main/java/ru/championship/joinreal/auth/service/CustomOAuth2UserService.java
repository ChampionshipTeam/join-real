package ru.championship.joinreal.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.auth.entity.AuthCredentials;
import ru.championship.joinreal.auth.entity.UserSocialAccount;
import ru.championship.joinreal.auth.repository.AuthCredentialsRepository;
import ru.championship.joinreal.auth.repository.UserSocialAccountRepository;
import ru.championship.joinreal.common.exception.ServiceException;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserSocialAccountRepository socialRepository;
    private final AuthCredentialsRepository credentialsRepository;
    private final AuthService authService;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId(); // например, "yandex"
        
        Map<String, Object> attributes = oAuth2User.getAttributes();
        String externalId = String.valueOf(attributes.get("id"));
        String email = (String) attributes.get("default_email");
        if (email == null) {
            email = (String) attributes.get("email");
        }

        // Проверяем, есть ли уже авторизованный пользователь (режим привязки)
        Authentication currentAuth = SecurityContextHolder.getContext().getAuthentication();
        Long currentUserId = null;
        if (currentAuth != null && currentAuth.getPrincipal() instanceof String) {
            try {
                currentUserId = Long.valueOf((String) currentAuth.getPrincipal());
            } catch (NumberFormatException ignored) {}
        }

        // 1. Ищем связку
        Optional<UserSocialAccount> socialAccountOpt = socialRepository.findByProviderAndExternalId(registrationId, externalId);
        
        Long finalUserId;

        if (currentUserId != null) {
            // Режим привязки
            if (socialAccountOpt.isPresent()) {
                if (!socialAccountOpt.get().getUserId().equals(currentUserId)) {
                    throw new OAuth2AuthenticationException("Yandex ID already linked.");
                }
                finalUserId = currentUserId; // Уже привязан к текущему
            } else {
                // Создаем привязку
                UserSocialAccount socialAccount = UserSocialAccount.builder()
                        .userId(currentUserId)
                        .provider(registrationId)
                        .externalId(externalId)
                        .email(email)
                        .build();
                socialRepository.save(socialAccount);
                finalUserId = currentUserId;
            }
        } else {
            // Режим обычного входа
            if (socialAccountOpt.isPresent()) {
                finalUserId = socialAccountOpt.get().getUserId();
            } else {
                // 2. Связки нет. Проверяем email
                if (email != null && credentialsRepository.findByEmail(email).isPresent()) {
                    // Email занят — запрещаем автоматическую регистрацию
                    throw new OAuth2AuthenticationException("Email already taken. Please login with password and link your account.");
                }
                
                // 3. Email свободен или его нет — создаем нового пользователя
                finalUserId = authService.registerExternalUser(registrationId, externalId, email, (String) attributes.get("display_name"));
            }
        }

        // Возвращаем объект пользователя для Spring Security, 
        // где в качестве имени (principal) будет наш внутренний userId
        return new DefaultOAuth2User(
                oAuth2User.getAuthorities(),
                Map.of(
                    "userId", finalUserId,
                    "email", email != null ? email : "",
                    "id", externalId
                ),
                "userId"
        );
    }
}
