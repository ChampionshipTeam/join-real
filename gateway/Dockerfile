FROM nginx:stable-alpine

# Удаляем стандартный конфиг
RUN rm /etc/nginx/conf.d/default.conf

# Создаем папку для сертификатов внутри образа
RUN mkdir -p /etc/nginx/certs

# Копируем конфиги из подпапки gateway
COPY gateway/nginx.conf /etc/nginx/nginx.conf
COPY gateway/cert /etc/nginx/cert
COPY gateway/proxy_params /etc/nginx/proxy_params

# Копируем сертификаты из gateway/cert в образ
# Это позволит образу работать "из коробки" даже без монтирования volumes
COPY gateway/cert/ /etc/nginx/certs/

EXPOSE 80 443
CMD ["nginx", "-g", "daemon off;"]