package ru.championship.joinreal.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import ru.championship.joinreal.jwt.BaseSecurityConfig;
import ru.championship.joinreal.jwt.JwtAuthenticationFilter;
import ru.championship.joinreal.jwt.JwtService;

@SpringBootApplication
@ComponentScan(basePackages = "ru.championship.joinreal")
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
