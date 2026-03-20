# To Do List: todo-service

Этот модуль реализует микросервис задач (`todo-service`) на Java 21 + Spring Boot 3.x.

## Что реализовано по ТЗ (todo-service)

- PostgreSQL хранение задач (JPA).
- Flyway миграция таблицы `tasks`.
- JWT проверка по RSA public key (подпись + `exp`) через Spring Security Resource Server.
- Из токена реально используются claims:
  - `sub` (username): пишется в `createdBy` / `updatedBy`.
  - `userId`: обязателен (если отсутствует/невалиден, вернется `401`).
  - `role`: используется для доступа (только `MANAGER` может менять статус).

## Требования к JWT

`Authorization: Bearer <jwt>`

Обязательные claims:

- `sub` (username)
- `userId`
- `role` (`USER` или `MANAGER`)
- `iat`
- `exp`

Алгоритм подписи: `RS256`.

Публичный ключ берется из файла (PEM сертификат или `PUBLIC KEY`) по настройке:

- `spring.security.oauth2.resourceserver.jwt.public-key-location`
- или переменная окружения `JWT_PUBLIC_KEY_LOCATION` (см. `application.yml`)

По умолчанию используется `src/main/resources/keys/public.pem`.

## API

Все endpoints требуют заголовок `Authorization: Bearer ...`.

1. `POST /api/tasks`
   - Создает задачу со статусом `NEW`.
   - `createdBy` берется из `sub` (username) токена.

Пример body:
```json
{ "title": "Task 1", "description": "..." }
```

2. `GET /api/tasks/{id}`
   - Возвращает задачу по id.

3. `PATCH /api/tasks/{id}/status`
   - Меняет статус задачи.
   - Доступ только для `role=MANAGER` (иначе `403`).
   - `updatedBy` берется из `sub` токена, `updatedAt` выставляется на сервере.

Пример body:
```json
{ "status": "DONE" }
```

## Ошибки

- Нет токена / токен битый / подпись не проходит / истек `exp` => `401 Unauthorized`.
- Токен валиден, но роль не подходит (`USER` на PATCH) => `403 Forbidden`.
- Задача не найдена => `404 Not Found`.

## Запуск (docker compose)

```bash
docker compose up --build
```

При необходимости подложить свой public key:

```bash
JWT_PUBLIC_KEY_LOCATION=file:/keys/public.pem docker compose up --build
```

## Тесты и покрытие

- `mvn test`
- `mvn verify` (включая JaCoCo check: `INSTRUCTION` >= 0.70)
