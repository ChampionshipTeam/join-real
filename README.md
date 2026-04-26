# Join Real — Микросервисная платформа для мероприятий

**Join Real** — это современная платформа для организации мероприятий, управления заявками и билетами. Проект построен на микросервисной архитектуре с использованием Java Spring Boot и React.

---

Проект реализован в рамках **Весенней проектной мастерской 2026**, проводимой **Т-Банком**.

### 👥 Команда разработки:
- **Шапошников Н.А.** ([Nikita22007](https://github.com/Nikita22007/)) — Архитектура, общие модули, авторизация, OAuth, развёртывание.
- **Савушкин Д.А.** ([Sovynhik](https://github.com/Sovynhik)) — Весь сервис мероприятий (события, заявки, избранное).
- **Прилепский И.А.** ([MinIlyap](https://github.com/MinIlyap)) — Сервис уведомлений, сервис файлов (аватары), Kafka.
- **Прилепский К.А.** ([YatokaiL](https://github.com/YatokaiL)) — QA-тестировщик, Backend-разработчик.
- **Gemini CLI** ([google-gemini](https://github.com/google-gemini/gemini-cli)) — Фронтенд-разработчик (реализация всего клиентского приложения).

**Координаторы проекта:** 
- [Михаил](https://github.com/cyberic-icus)
- [Сергей](https://github.com/tishin-serg)

---

## 🏗 Архитектура и сервисы

Проект разделен на следующие компоненты:
- **authservice**: Аутентификация, JWT, интеграция с Yandex OAuth.
- **userservice**: Профили пользователей и их метаданные.
- **eventservice**: Управление событиями, заявками и избранным.
- **notificationservice**: Система уведомлений (через Kafka).
- **fileservice**: Работа с S3 (MinIO) и метаданными файлов.
- **common**: Общие DTO, константы и утилиты, используемые всеми микросервисами.
- **jwt**: Общий модуль для конфигурации безопасности и валидации токенов.
- **frontend**: Клиентское приложение на React 19.
- **gateway**: Nginx, обеспечивающий SSL-терминацию и маршрутизацию.

---

## 🚀 Режимы запуска

### 1. Локальная разработка (Infrastructure-only)
Используется, когда вы запускаете сервисы через IDE. Поднимает только базы данных, Kafka и MinIO.
```bash
docker-compose up -d
```
*   **Порты:** Базы данных доступны на портах `5433-5437`, Kafka на `9092`, MinIO на `9000/9001`.
*   **Конфигурация:** Сервисы в IDE должны смотреть на `localhost:порт`.

### 2. Полный запуск (Production/Staging)
Используется для развертывания всех сервисов в контейнерах.

**1. Сборка Docker-образов:**
При первом запуске или после изменения кода сервисов выполните сборку:
```bash
docker compose -f prod.docker-compose.yml build
```

**2. Публикация в реестр (опционально):**
Если образы нужно отправить в удаленное хранилище (например, GitHub Packages):
```bash
docker compose -f prod.docker-compose.yml push
```

**3. Запуск сервисов:**
```bash
docker compose -f prod.docker-compose.yml up -d
```

*   **Важно:** В этом режиме ожидается наличие SSL-сертификатов и настроенного домена (см. раздел SSL ниже).
*   **Gateway:** Слушает порты `80` и `443`. Автоматически редиректит на HTTPS.

---

## 🔐 Настройка SSL (HTTPS)

Для работы в режиме `prod` необходимо предоставить SSL-сертификаты для Nginx.
1.  Поместите файлы сертификатов в директорию `gateway/cert/`:
    - `gateway/cert/certificate.crt`
    - `gateway/cert/certificate.key`
2.  При сборке образа `gateway` эти файлы будут скопированы в `/etc/nginx/certs/`.
3.  Если вы используете другой домен, обновите `server_name` в `gateway/nginx.conf`.

---

## 🔑 Настройка Yandex OAuth

Для работы входа через Яндекс:
1.  Зарегистрируйте приложение в [Яндекс ID](https://oauth.yandex.ru/).
2.  Укажите Redirect URI: `https://join-real.ru/login/oauth2/code/yandex`.
3.  Полученные `client-id` и `client-secret` необходимо прописать в `authservice/src/main/resources/application.yaml`.

---

## 📦 GitHub Container Registry (GHCR)

Проект настроен на использование образов из реестра GitHub. 

### Смена владельца образов
Образы в `prod.docker-compose.yml` используют префикс `ghcr.io/championshipteam/`. Если вы планируете использовать собственный репозиторий, необходимо заменить этот префикс на `ghcr.io/ВАШ_ЛОГИН/` во всех сервисах файла `prod.docker-compose.yml`.

---

## 🛠 Технологический стек

- **Backend:** Java 17, Spring Boot 4.0.3, Spring Security OAuth2.
- **Frontend:** React 19, TypeScript, Vite, Tailwind CSS.
- **Data:** PostgreSQL, Liquibase.
- **Messaging:** Apache Kafka.
- **Storage:** MinIO (S3).
- **Gateway:** Nginx.

---

## 📝 Разработка Frontend

Для локального запуска фронтенда в режиме разработки:
```bash
cd frontend
npm install
npm run dev
```
**Важно:** Фронтенд настроен на взаимодействие с API через Gateway. При локальном запуске убедитесь, что Gateway (Nginx) запущен и корректно проксирует запросы на `localhost:5173`. Основной адрес для работы с приложением — `http://join-real.ru` (или `localhost`, в зависимости от настроек `hosts`).

---

## 📝 Лицензия

Этот проект является образовательной разработкой в рамках программы Т-Банка.
