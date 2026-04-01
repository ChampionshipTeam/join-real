# 1. Этап сборки (Build stage)
FROM gradle:9.3.1-jdk17 AS build
WORKDIR /app

COPY . .
# Сборка JAR.
# Используем ./gradlew для гарантии версии, bootJar — специфичная задача Spring Boot
RUN ./gradlew notificationservice:bootJar --no-daemon -x test

# 2. Этап запуска (Run stage)
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

EXPOSE 8085

# Spring Boot приложения часто пишут логи или временные файлы в /tmp
VOLUME /tmp

# Копируем только готовый JAR
COPY --from=build /app/notificationservice/build/libs/*.jar app.jar

# Рекомендуемые параметры для Spring Boot в контейнере
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]