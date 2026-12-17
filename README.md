# Контрольна робота — Employee Management Security
Ковальчук Дар’я Миколаївна, ЗУП-241. Варіант 1.
Java 17, Spring Boot, MVC, JPA, H2, Security, JWT HS256, BCrypt, SLF4J.

## Запуск у Codespaces
```bash
read -s -p 'Admin password: ' ADMIN_PASSWORD; export ADMIN_PASSWORD; echo
mvn spring-boot:run
```
Введіть тестовий пароль від 8 символів. H2 та ключ JWT створюються заново при запуску. Не публікуйте паролі або токени. Навчальний локальний сервер, не production.

## API
| Метод | Шлях | Доступ |
|---|---|---|
| POST | /api/auth/register | всі |
| POST | /api/auth/login | всі |
| GET, PUT | /api/users/me | власний профіль |
| GET | /api/users | ADMIN |
| PUT | /api/users/{id}/role | ADMIN |
| GET | /api/departments, /api/projects, /api/employees | USER, ADMIN |
| POST, PUT, DELETE | /api/departments, /api/projects (PUT/DELETE з id) | ADMIN |
| GET | /api/departments/{id}/employees | USER, ADMIN |
| POST | /api/employees | USER, ADMIN |
| PUT | /api/employees/{id} | власник або ADMIN |
| DELETE | /api/employees/{id} | ADMIN |
| POST | /api/employees/{id}/projects/{projectId} | власник або ADMIN |

Власник співробітника — обліковий запис, який створив запис; ownerId встановлюється сервером. Роль при реєстрації завжди USER. JWT діє одну годину.

## Тестування у другому терміналі
```bash
curl -i -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' -d '{"username":"ivan","email":"ivan@example.test","password":"TestPass123"}'
USER_TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"username":"ivan","password":"TestPass123"}' | python3 -c 'import json,sys; print(json.load(sys.stdin)["token"])')
curl -i localhost:8080/api/employees
curl -i -X POST localhost:8080/api/departments -H "Authorization: Bearer $USER_TOKEN" -H 'Content-Type: application/json' -d '{"name":"IT"}'
read -s -p 'Admin password: ' ADMIN_PASS; echo
ADMIN_TOKEN=$(printf '%s' "$ADMIN_PASS" | python3 -c 'import json,sys; print(json.dumps({"username":"admin","password":sys.stdin.read()}))' | curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' -d @- | python3 -c 'import json,sys; print(json.load(sys.stdin)["token"])'); unset ADMIN_PASS
curl -i -X POST localhost:8080/api/departments -H "Authorization: Bearer $ADMIN_TOKEN" -H 'Content-Type: application/json' -d '{"name":"IT"}'
curl -i -X POST localhost:8080/api/projects -H "Authorization: Bearer $ADMIN_TOKEN" -H 'Content-Type: application/json' -d '{"name":"CRM","description":"Corporate project"}'
curl -i -X POST localhost:8080/api/employees -H "Authorization: Bearer $USER_TOKEN" -H 'Content-Type: application/json' -d '{"firstName":"Ivan","lastName":"Petrenko","email":"employee@example.test","position":"Developer","salary":30000,"departmentId":1}'
curl -i -X POST localhost:8080/api/employees/1/projects/1 -H "Authorization: Bearer $USER_TOKEN"
curl -i localhost:8080/api/departments/1/employees -H "Authorization: Bearer $USER_TOKEN"
```
Очікувані статуси: 201, 401 без JWT, 403 для USER при створенні відділу, 200 для читання та призначення проєкту. ID наведені для чистої бази. Перевірте також 400 (некоректні дані), 404 (відсутній запис), 409 (конфлікт), 204 (видалення).
