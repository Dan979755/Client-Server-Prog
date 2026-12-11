# Умный автобус — система управления салоном с IoT-интеграцией

Семестровый проект, вариант 4. REST API на Spring Boot для автоматического управления
микроклиматом, освещением и музыкой в салоне автобуса по данным датчиков (CO₂, температура,
влажность, освещённость). Поддерживается ручное управление. Фронтенда нет — всё проверяется через Swagger UI.

## Стек

- Java 17, Spring Boot 4, Maven
- MVC без view-слоя: Controller → Service → Repository
- PostgreSQL, Spring Data JPA
- Spring Security: stateless, JWT в HttpOnly-cookie; access-токен на сервере не хранится,
  refresh-токен хранится только как SHA-256 хэш
- springdoc-openapi (Swagger UI), Bean Validation
- Apache POI (XLSX с графиками), Jackson YAML (режимы из файла)
- SSE для уведомлений, `@Scheduled` и `@Async` для фоновых задач, логи в консоль и `logs/smartbus.log`

## Модели

| Сущность | Назначение |
|---|---|
| `Bus` | автобус: модель, маршрут, текущий режим, показания датчиков |
| `Sensor` | показание датчика: тип, значение, время |
| `Mode` | режим: музыка и целевые значения температуры, влажности, CO₂, освещённости |
| `ManualOverride` | ручная команда устройству салона |
| `SensorType` | `CO2, HUMIDITY, TEMP, LIGHT` |
| `MusicType` | `CLASSICAL, POP, HARD_ROCK` |
| `ModeType` | `AUTO, ECO, COMFORT` |
| `ActuatorType` | кондиционер, обогрев, вентиляция, увлажнитель, свет, музыка |
| `SensorTargetDTO` | целевое значение датчика в режиме |
| `User`, `Role`, `Permission` | пользователи, роли, права (`BUS:READ`, `CABIN:WRITE`, …) |

## API

Эндпоинты из задания:

| Метод | Путь | Описание |
|---|---|---|
| PUT | `/api/mode/{id}/settings` | изменить настройки режима (только переданные поля) |
| GET | `/api/cabin/status?busId=1` | последнее состояние датчиков, цели режима и состояние устройств |
| POST | `/api/sensors` | данные с датчика |

Дополнительно из задания:

| Метод | Путь | Описание |
|---|---|---|
| GET | `/api/sensors/chart?busId=1&type=TEMP` | данные для графика: среднее по интервалам, мин/макс/среднее, цель |
| GET | `/api/reports/sensors.xlsx?busId=1` | XLSX с графиками по всем датчикам |
| POST | `/api/modes/reload-yaml` | перечитать режимы из `modes.yaml` |
| POST | `/api/modes/upload-yaml` | добавить и обновить режимы из загруженного YAML |

Остальное:

| Путь | Описание |
|---|---|
| `/api/buses` | CRUD автобусов, `PATCH /{id}/mode` — смена режима, `POST /import` — загрузка из CSV |
| `/api/modes` | CRUD режимов |
| `/api/sensors` | CRUD показаний (список с фильтром по автобусу и типу) |
| `/api/cabin/{busId}/manual` | ручное управление устройствами (POST — команда, DELETE — вернуть в авто) |
| `/api/notifications/stream` | SSE-лента уведомлений; `GET /api/notifications` — последние уведомления |
| `/api/reports/telemetry.csv` | CSV показаний одного датчика |
| `/api/reports/generate`, `/api/reports/files/{id}` | асинхронный отчёт и его скачивание |
| `/api/users`, `/api/roles`, `/api/permissions` | CRUD пользователей, ролей и прав |
| `/api/auth/login`, `/refresh`, `/logout`, `/info`, `/change_password` | аутентификация |

## Как работает автоматика

По последним показаниям и целям режима система решает, какие устройства включить:

- температура выше цели → кондиционер, ниже → обогрев;
- CO₂ выше цели → вентиляция;
- влажность ниже цели → увлажнитель;
- освещённость ниже цели → свет;
- музыка играет жанр режима (в ECO выключена).

Допуски зависят от режима: COMFORT — самые строгие (±0.5 °C), AUTO — средние (±1 °C),
ECO — широкие (±2 °C, устройства включаются реже). Ручная команда важнее автоматики, пока её не отменят.
Если показание переходит в опасную зону (CO₂ > 1000 ppm, температура > 30 или < 10 °C,
влажность < 25 или > 75 %), приходит уведомление в SSE-ленту и в лог.

Для демонстрации без оборудования работает симулятор датчиков (раз в 30 секунд по каждому автобусу),
отключается в `application.yaml`: `app.simulator.enabled: false`.

## Собственная валидация и исключения

- `@ValidSensorValue` — значение датчика в физическом диапазоне своего типа (влажность 0..100 %, CO₂ 0..5000 ppm…).
- `@ValidModeTargets` — цели режима безопасны для пассажиров (16..28 °C, 30..70 %, 400..1200 ppm, 50..1000 лк).
- `@ValidManualCommand` — жанр музыки указывается только для команды MUSIC.
- Исключения `ResourceNotFoundException` (404), `DuplicateResourceException`, `ModeInUseException` (409),
  `InvalidSensorValueException`, `InvalidRequestException`, `InvalidFileException` (400), `InvalidTokenException` (401)
  наследуются от `ApiException` и обрабатываются в `ApiExceptionHandler`.

## Роли и пользователи по умолчанию

| Логин / пароль | Роль | Что может |
|---|---|---|
| `admin` / `admin` | ADMIN | всё |
| `manager` / `manager` | MANAGER | диспетчер: автобусы, режимы, показания, управление салоном, отчёты |
| `user` / `user` | USER | водитель: просмотр и ручное управление салоном |
| `device` / `device` | DEVICE | IoT-датчик: только `POST /api/sensors` |

Роль MODERATOR создаётся без пользователя — только просмотр.

## Запуск

1. В PostgreSQL (например, через DBeaver) создайте базу `SmartBus`.
2. Укажите логин и пароль БД в `run.bat` и запустите его (или `mvnw spring-boot:run`).
   Таблицы, режимы из `modes.yaml`, пользователи и роли создадутся сами.
3. По желанию выполните `db/dump.sql` в DBeaver — добавятся 3 тестовых автобуса с показаниями за сутки.
4. Откройте http://localhost:8081/swagger-ui/index.html, выполните `POST /api/auth/login`
   с `{"username":"admin","password":"admin"}`, дальше любые запросы.

## Структура

```
api/          интерфейсы контроллеров с документацией Swagger
controller/   реализации API, SSE-лента
service/      бизнес-логика (автоматика, ручное управление, графики, импорт)
report/       экспорт XLSX и CSV
repository/   Spring Data JPA
model/        JPA-сущности и перечисления
dto/          запросы, ответы, события
mapper/       преобразование сущностей в DTO
validation/   собственные аннотации валидации
exception/    собственные исключения и обработчик
scheduler/    симулятор датчиков, суточный отчёт
subcriber/    асинхронная генерация отчётов
config/       безопасность, начальные данные, логирование запросов
jwt/          JWT-фильтр и провайдер токенов
db/dump.sql   схема и тестовые данные
modes.yaml    режимы салона
```
