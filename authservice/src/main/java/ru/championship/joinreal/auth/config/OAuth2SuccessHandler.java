package ru.championship.joinreal.auth.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import ru.championship.joinreal.auth.dto.TokenResponse;
import ru.championship.joinreal.auth.service.AuthService;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final AuthService authService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        
        Long userId = oAuth2User.getAttribute("userId");
        String email = oAuth2User.getAttribute("email");

        TokenResponse tokenResponse = authService.createTokenResponseForOAuth(userId, email);

        // Динамически определяем схему и хост (чтобы работало и на локалке, и на сервере)
        String scheme = request.getScheme();
        String host = request.getServerName();
        int port = request.getServerPort();

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(scheme + "://" + host);
        
        // Добавляем порт, если он не стандартный (80/443)
        if (!((scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443))) {
            uriBuilder.port(port);
        }

        String targetUrl = uriBuilder.path("/login/callback")
                .queryParam("accessToken", tokenResponse.getAccessToken())
                .queryParam("refreshToken", tokenResponse.getRefreshToken())
                .queryParam("expiresIn", tokenResponse.getAccessTokenLifetime())
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
