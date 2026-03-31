package ru.championship.joinreal.auth.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.http.HttpStatus;
import ru.championship.joinreal.common.exception.ServiceException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
public class CustomFeignErrorDecoder implements ErrorDecoder {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        String message = "Internal service error";
        try {
            if (response.body() != null) {
                String body = IOUtils.toString(response.body().asInputStream(), StandardCharsets.UTF_8);
                log.error("Error from downstream service ({}): {}", methodKey, body);
                try {
                    // Пытаемся распарсить JSON
                    Map<String, Object> map = objectMapper.readValue(body, Map.class);
                    if (map.containsKey("message") && map.get("message") != null) {
                        message = map.get("message").toString();
                    } else if (map.containsKey("error") && map.get("error") != null) {
                        message = map.get("error").toString();
                    } else {
                        message = body;
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse error body as JSON: {}", e.getMessage());
                    message = body;
                }
            }
        } catch (IOException ignored) {}

        HttpStatus status = HttpStatus.valueOf(response.status());
        log.error("Returning ServiceException for {}: status={}, message={}", methodKey, status, message);
        return new ServiceException(message, status);
    }
}
