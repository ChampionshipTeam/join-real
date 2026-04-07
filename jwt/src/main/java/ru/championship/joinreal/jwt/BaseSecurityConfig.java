package ru.championship.joinreal.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import org.springframework.beans.factory.annotation.Value;
import java.util.Optional;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class BaseSecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    // Опциональные бины для OAuth2 (будут только в authservice)
    private final Optional<OAuth2UserService<OAuth2UserRequest, OAuth2User>> oAuth2UserService;
    private final Optional<AuthenticationSuccessHandler> oAuth2SuccessHandler;
    private final Optional<AuthenticationFailureHandler> oAuth2FailureHandler;

    @Value("${internal.system-token:my_super_secret_system_token_123}")
    private String systemToken;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/me").authenticated()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/auth/**",
                                "/oauth2/**",
                                "/login/oauth2/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthFilter, org.springframework.security.oauth2.client.web.OAuth2LoginAuthenticationFilter.class);

        // Настройка OAuth2, если переданы хендлеры (только для authservice)
        if (oAuth2UserService.isPresent() && oAuth2SuccessHandler.isPresent()) {
            http.oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(userInfo -> userInfo.userService(oAuth2UserService.get()))
                .successHandler(oAuth2SuccessHandler.get())
                .failureHandler(oAuth2FailureHandler.orElse(null))
            );
        }

        if (systemToken != null && !systemToken.isEmpty()) {
            http.addFilterBefore(new InternalAuthFilter(systemToken), JwtAuthenticationFilter.class);
        }

        return http.build();
    }
}
