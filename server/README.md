# Сервер и БД для курсовой

Сервер реализован на **Ktor**.  
База данных реализована на **SQLite** (схема создается автоматически через Exposed).

## Что уже реализовано
- собственный сервер (`server` модуль);
- собственная база данных (`server-data/tours.db`);
- API:
  - `POST /auth/register`
  - `POST /auth/login`
  - `GET /tours?query=...`
  - `GET /tours/{id}`
  - `POST /bookings` (требует Bearer token)
  - `GET /bookings/my` (требует Bearer token)

## Как запустить сервер
Из корня проекта:

```powershell
.\gradlew.bat :server:run
```

По умолчанию сервер стартует на `http://localhost:8080`.

## Где хранится БД
- файл БД: `server-data/tours.db`
- при первом запуске:
  - создаются таблицы `users`, `tours`, `bookings`;
  - добавляется тестовый пользователь:
    - `ivan@example.com`
    - пароль `123456`;
  - добавляется набор туров.

## Как подключить приложение Android
В файле:

`app/src/main/java/com/example/kursovaya_tours/data/remote/RemoteConfig.kt`

уже выставлено:

```kotlin
const val BASE_URL = "http://10.0.2.2:8080/"
```

Для эмулятора `10.0.2.2` — это localhost вашего ПК, где запущен сервер.

## Если запуск на реальном телефоне
Замените `BASE_URL` на IP вашего ПК в локальной сети, например:

```kotlin
const val BASE_URL = "http://192.168.0.15:8080/"
```

и убедитесь, что телефон и ПК в одной сети.
