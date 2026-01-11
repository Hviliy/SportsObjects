# Объекты спорта

> Учебный проект по бэкенду Java, вариант 7: данные об объектах спорта из csv, 3 режима хранения (CSV / JDBC(H2) / JPA(H2)), Swagger, Spring Security и автотесты. Выполнил Данила Копылов

---

## 🧰 Стек
- Java 21
- Spring Boot
- Spring Web
- H2 Database (in-memory)
- JDBC
- Spring Data JPA (Hibernate)
- Spring Security (HTTP Basic)
- springdoc-openapi (Swagger UI)
- JUnit + Mockito + MockMvc (тесты)

---

## ✅ Функционал

### CRUD (REST)
- Получение списка объектов
- Получение объекта по id
- Создание
- Обновление
- Удаление

### Уникальные запросы (REST)
- Топ регионов по количеству объектов
- Поиск по подстроке (название/адрес)
- Выборка по диапазону дат внесения в реестр
- Статистика по датам (min/max/null)
- Случайная выборка N объектов

### Профили (режимы работы)
- **CsvEngine** — хранение в памяти, загрузка из CSV
- **JdbcEngine** — хранение в H2 через JDBC, первичная загрузка из CSV
- **JpaEngine** — хранение в H2 через JPA (Hibernate), первичная загрузка из CSV + пользователи безопасности из БД

### Безопасность
- HTTP Basic авторизация
- `/api/**` доступно ролям `user` и `admin`
- `/admin/**` доступно только `admin`
- Swagger UI и `/v3/api-docs/**` доступны без авторизации
- H2-console доступен без авторизации

---

## 📁 Структура проекта (основное)
- `src/main/java/.../controller` — контроллеры (CRUD + query)
- `src/main/java/.../service` — сервисы (по профилям) + query-сервисы (по профилям)
- `src/main/java/.../repository` — CSV/JDBC/JPA репозитории
- `src/main/java/.../security` — сущность пользователя, репозиторий, UserDetailsService, инициализация
- `src/main/resources/` — `application.properties`, `application-jpaengine.properties`, `schema.sql`, CSV файл
- `src/test/java/...` — тесты (SpringBootTest + Mockito + WebMvcTest)

---

## 🚀 Запуск приложения

### 1) Сборка
```
mvn clean package
```
### 2) Запуск
```
mvn spring-boot:run
```
### 3) Запуск тестов
```
mvn test
```

---

## ⚙️ Профили (CsvEngine / JdbcEngine / JpaEngine)

### Профили задаются в application.properties
```
spring.profiles.active=JpaEngine(JdbcEngine или CsvEngine)
```

---

## 🔐 Безопасность (Spring Security)
Тип авторизации: **HTTP Basic**

Права:
- `/api/**` — роли `user` и `admin`
- `/admin/**` — только `admin`

Swagger и H2-console разрешены без авторизации:
- `/swagger-ui/**`, `/v3/api-docs/**`
- `/h2-console`

### Пользователи
**CsvEngine / JdbcEngine (in-memory):**
- `user / userPass` — user 
- `admin / adminPass` — admin

**JpaEngine (пользователи в БД, создаются при старте):**
- `user / userPass` — role_user
- `admin / adminPass` — role_admin + role_user

---

## 🧭 Swagger
Swagger UI: http://localhost:8080/swagger-ui/index.html

### Авторизация в Swagger

В Swagger UI нажимаем Authorize и вводим user/userPass или admin/adminPass.

---

## 🗄️ H2 Database

H2 Console: http://localhost:8080/h2-console

Параметры подключения:
- JDBC URL: jdbc:h2:mem:sportsdb
- User Name: sa
- Password: (пусто)

---

## 📌 Основные эндпоинты

### CRUD
- GET /api/objects
- GET /api/objects/{id}
- POST /api/objects
- PUT /api/objects
- DELETE /api/objects/{id}

### Уникальные запросы
- GET /api/objects/query/top-regions
- GET /api/objects/query/search
- GET /api/objects/query/date-between
- GET /api/objects/query/date-stats
- GET /api/objects/query/random
- GET /admin/ping - проверка на админа
