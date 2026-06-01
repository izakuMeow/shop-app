# Shop App

Фейковый магазин, использующий Fake Tinkoff Payment API для обработки платежей.

## Стек

- Java 21
- Spring Boot 3.5.15
- Thymeleaf
- PostgreSQL 17
- Maven
- Bootstrap 5

## Связанный проект

Работает в паре с [tinkoff-fake-payment-api](https://github.com/izakuMeow/tinkoff-fake-payment-api) (порт 8080)

## Установка и запуск

### 1. Создать базу данных
psql -U postgres
CREATE DATABASE shop;
\q

### 2. Создать таблицы
psql -U postgres -d shop

CREATE TABLE products (
id          SERIAL PRIMARY KEY,
name        VARCHAR(100) NOT NULL,
price       BIGINT NOT NULL,
description VARCHAR(500)
);

CREATE TABLE orders (
id          SERIAL PRIMARY KEY,
product_id  INTEGER NOT NULL,
status      VARCHAR(50) NOT NULL,
payment_id  VARCHAR(50),
payment_url VARCHAR(500)
);

INSERT INTO products (name, price, description) VALUES
('Ноутбук', 9999900, 'Мощный ноутбук для разработки'),
('Мышь', 299900, 'Беспроводная мышь'),
('Клавиатура', 499900, 'Механическая клавиатура');

### 3. Настроить подключение к БД
Скопировать `src/main/resources/application-local.properties.example`
и переименовать в `application-local.properties`.
Вписать свой пароль от PostgreSQL.

### 4. Запустить платёжку
cd ../tinkoff-fake-payment-api
./mvnw spring-boot:run

### 5. Запустить магазин
./mvnw spring-boot:run

Магазин запустится на порту **8081**.

## Сценарий оплаты

1. Открыть http://localhost:8081
2. Выбрать товар → нажать Купить
3. Нажать Перейти к оплате
4. Нажать Оплатить
5. Статус заказа → CONFIRMED