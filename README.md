# Лабораторна робота №2 — User Management
Ковальчук Дар’я Миколаївна, ЗУП-241. Варіант 1.
Java 17, Spring Boot, Spring MVC, Spring Security, JWT (HS256), JPA, H2, SLF4J/Logback.

## Запуск у Codespaces
У терміналі виконайте `read -s -p 'Admin password: ' ADMIN_PASSWORD; export ADMIN_PASSWORD; echo` (введіть власний тестовий пароль від 8 символів), потім `mvn spring-boot:run`. Сервер слухає localhost:8080. H2 та ключ JWT створюються заново при кожному запуску. Паролі зберігаються як BCrypt-хеші. Не використовуйте реальні паролі. Для навчального локального запуску, не для production.

## Тестування
У другому терміналі або Postman (через приватний forwarded port Codespaces) виконайте запити. Для JSON встановіть Content-Type: application/json. Для захищених запитів — Authorization: Bearer TOKEN. Токени діють одну годину. Не публікуйте токени або паролі на скріншотах.

| Метод | Шлях | JSON / доступ | Очікуваний статус |
|---|---|---|---|
| POST | /api/auth/register | {"username":"ivan","email":"ivan@example.test","password":"TestPass123"} | 201 |
| POST | /api/auth/login | {"username":"ivan","password":"TestPass123"} | 200 |
| POST | /api/auth/login | username admin, власний пароль запуску | 200 |
| GET | /api/users | без токена | 401 |
| GET | /api/users | токен ivan | 403 |
| GET | /api/users/me | токен ivan | 200 |
| GET | /api/users | токен admin | 200 |
| PUT | /api/users/2/role | {"role":"ADMIN"}, токен admin | 200 |
| PUT | /api/users/2 | {"email":"new@example.test"}, токен admin | 200 |
| POST | /api/auth/register | {} | 400 |
| GET | /api/users/999 | токен admin | 404 |
| DELETE | /api/users/2 | токен admin | 204 |

ID 2 очікується для першого зареєстрованого користувача; перевірте фактичний ID у відповіді. Роль перевіряється за поточним записом у БД. Логи містять метод, шлях та статус, без паролів і токенів.
