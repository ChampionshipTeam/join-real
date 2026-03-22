package ru.championship.joinreal.auth.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.apache.commons.io.IOUtils;
import org.springframework.http.HttpStatus;
import ru.championship.joinreal.common.exception.ServiceException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class CustomFeignErrorDecoder implements ErrorDecoder {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        String message = "Internal service error";
        try {
            if (response.body() != null) {
                String body = IOUtils.toString(response.body().asInputStream(), StandardCharsets.UTF_8);
                try {
                    // Пытаемся распарсить JSON, если user-service вернул стандартную ошибку Spring
                    Map<?, ?> map = objectMapper.readValue(body, Map.class);
                    if (map.containsKey("message")) {
                        message = map.get("message").toString();
                    } else if (map.containsKey("error")) {
                        message = map.get("error").toString();
                    } else {
                        message = body;
                    }
                } catch (Exception e) {
                    message = body;
                }
            }
        } catch (IOException ignored) {}

        HttpStatus status = HttpStatus.valueOf(response.status());
        return new ServiceException(message, status);
    }
}
