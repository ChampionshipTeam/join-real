package ru.championship.joinreal.auth.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class OAuth2FailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String scheme = request.getScheme();
        String host = request.getServerName();
        int port = request.getServerPort();

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(scheme + "://" + host);
        if (!((scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443))) {
            uriBuilder.port(port);
        }

        String targetUrl = uriBuilder.path("/login")
                .queryParam("error", exception.getLocalizedMessage())
                .build()
                .encode(java.nio.charset.StandardCharsets.UTF_8)
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
