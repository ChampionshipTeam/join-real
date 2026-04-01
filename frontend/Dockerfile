# Этап 1: Сборка Vite
FROM node:20-alpine AS build-stage
WORKDIR /app

# Копируем файлы из подпапки frontend
COPY frontend/package*.json ./

# ИСПРАВЛЕНИЕ ЗДЕСЬ: Игнорируем конфликты версий (Peer Dependencies)
RUN npm install --legacy-peer-deps

COPY frontend/ .
RUN npm run build

# Этап 2: Nginx
FROM nginx:stable-alpine
COPY --from=build-stage /app/dist /usr/share/nginx/html
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]