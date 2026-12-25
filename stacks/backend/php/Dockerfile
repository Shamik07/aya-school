# syntax=docker/dockerfile:1

FROM composer:2 AS composer_bin

FROM php:8.4-fpm-alpine AS base

RUN apk add --no-cache \
    freetype-dev \
    icu-dev \
    libjpeg-turbo-dev \
    libpng-dev \
    libxml2-dev \
    libzip-dev \
    oniguruma-dev \
    unzip \
    && docker-php-ext-configure gd --with-freetype --with-jpeg \
    && docker-php-ext-install -j"$(nproc)" \
        gd \
        intl \
        mbstring \
        mysqli \
        opcache \
        pdo \
        pdo_mysql \
        xml \
        zip \
    && rm -rf /var/cache/apk/*

RUN php -r 'exit(extension_loaded("fileinfo") && extension_loaded("curl") ? 0 : 1);' \
    && mkdir -p /var/lib/aya/dms \
    && chown -R www-data:www-data /var/lib/aya/dms \
    && chmod 0750 /var/lib/aya/dms

RUN { \
    echo "display_errors = Off"; \
    echo "display_startup_errors = Off"; \
    echo "log_errors = On"; \
    echo "error_log = /proc/self/fd/2"; \
    echo "error_reporting = E_ALL & ~E_DEPRECATED"; \
    echo "upload_max_filesize = 100M"; \
    echo "post_max_size = 104M"; \
    echo "memory_limit = 64M"; \
    echo "expose_php = Off"; \
    echo "opcache.enable = 1"; \
    echo "opcache.memory_consumption = 32"; \
    echo "opcache.interned_strings_buffer = 8"; \
    echo "opcache.max_accelerated_files = 4096"; \
    echo "opcache.validate_timestamps = 0"; \
    } > /usr/local/etc/php/conf.d/aya.ini

RUN { \
    echo "[www]"; \
    echo "pm = ondemand"; \
    echo "pm.max_children = 10"; \
    echo "pm.process_idle_timeout = 10s"; \
    echo "pm.max_requests = 500"; \
    echo "clear_env = no"; \
    } > /usr/local/etc/php-fpm.d/zz-aya.conf

WORKDIR /var/www/html

FROM base AS dev
COPY --from=composer_bin /usr/bin/composer /usr/bin/composer
COPY composer.json composer.lock* ./
RUN composer install --no-interaction --no-progress
COPY . .
RUN composer dump-autoload --optimize

FROM base AS prod
COPY --from=composer_bin /usr/bin/composer /usr/bin/composer
COPY composer.json composer.lock ./
RUN composer install --no-dev --optimize-autoloader --no-interaction --no-progress \
    && rm -f /usr/bin/composer
COPY app ./app
COPY public ./public
COPY src ./src
COPY phpstan.neon ./phpstan.neon
