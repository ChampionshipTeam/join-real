package ru.championship.joinreal.auth.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import ru.championship.joinreal.auth.dto.UserCreateRequest;
import ru.championship.joinreal.auth.dto.UserInfoDTO;

import java.util.Map;

import ru.championship.joinreal.auth.config.CustomFeignErrorDecoder;
import org.springframework.context.annotation.Bean;
import feign.codec.ErrorDecoder;

@FeignClient(name = "user-service", url = "${user-service.url:http://localhost:8082}", configuration = UserClient.Configuration.class)
public interface UserClient {

    @PostMapping("/user/create")
    Map<String, Object> createUser(
            @RequestHeader("Authorization") String token,
            @RequestBody UserCreateRequest userInfo
    );

    class Configuration {
        @Bean
        public ErrorDecoder errorDecoder() {
            return new CustomFeignErrorDecoder();
        }
    }
}
