# Service Program on Spring

Веб-приложение на **Spring Boot** для автоматизации работы сервисных центров и партнёров с производителем/поставщиком оборудования: каталог техники и деталировок (взрыв-схем), заказ запчастей (платный и гарантийный), формирование гарантийных отчётов (актов), панель администратора и двусторонняя интеграция с **1С:Предприятие** (включая встроенный веб-эмулятор 1С).

---

## Содержание

- [Основные возможности](#основные-возможности)
- [Технологический стек](#технологический-стек)
- [Структура проекта](#структура-проекта)
- [База данных и статусы](#база-данных-и-статусы)
- [Безопасность](#безопасность)
- [API и интеграция с 1С](#api-и-интеграция-с-1с)
- [Настройка и запуск](#настройка-и-запуск)
- [Лицензия](#лицензия)

---

## Основные возможности

### Кабинет сервисного центра / партнёра (`USER`)
- Просмотр иерархического каталога категорий и моделей оборудования.
- Просмотр узлов (деталировок) со схемами и таблицей запчастей (артикул, цена, наличие, номер на схеме).
- Работа с корзиной и оформление **платных заказов** (`PAID`).
- Оформление **гарантийных заказов** (`WARRANTY`) с указанием серийного номера, даты продажи, наработки, состояния масла, описания дефекта и приложением файлов.
- Просмотр истории заказов и отслеживание этапов обработки.
- Скачивание акта об отказе в гарантии (если по заявке получен отказ).
- Формирование гарантийных отчётов (актов) за выбранный период по выполненным рекламациям.
- Редактирование профиля и смена пароля.

### Панель администратора (`ADMIN`)
- Управление деревом категорий и оборудования: создание, переименование, перенос между категориями, изменение порядка (drag-and-drop), загрузка фото и описания, удаление.
- Управление деталировками (узлами): создание, загрузка и обновление изображений схем, переименование, привязка к оборудованию, изменение порядка узлов и нумерации запчастей на схеме, поиск неиспользуемых узлов («сирот»).
- Управление справочником запчастей (поиск, пагинация, фильтр неиспользуемых, добавление).
- Управление пользователями (создание, редактирование, удаление, поиск с пагинацией).

### Интеграция с 1С и веб-эмулятор
- Выгрузка новых заказов и подтверждение их загрузки в 1С.
- Передача из 1С логистических данных (трек-номер, ТК, дата отгрузки), стоимости ремонта и актов отказа в гарантии (с файлом).
- Согласование гарантийных отчётов (актов) со стороны 1С.
- Пакетное обновление справочника запчастей из 1С.
- Синхронизация контрагентов (создание клиентов из 1С и передача `onec_guid` для созданных вручную пользователей).
- Встроенный веб-интерфейс `/1c-simulator.html` для тестирования всех сценариев обмена с 1С без развёртывания внешней базы 1С.

---

## Технологический стек

- **Язык и платформа:** Java 17, Spring Boot 4.1.1 (упаковка `war`, встроенный Tomcat)
- **Web и документация:** Spring Web MVC, Springdoc OpenAPI / Swagger UI (`3.1.1`), Thymeleaf (зависимость подключена; интерфейс реализован на статических HTML/JS-страницах)
- **Данные и миграции:** Spring Data JPA (Hibernate), PostgreSQL, Liquibase
- **Безопасность и валидация:** Spring Security (Form Login + Cookie CSRF + BCrypt), Hibernate Validator
- **Сборка и утилиты:** Gradle (Gradle Wrapper), Lombok (`9.5.0`)
- **Тестирование:** JUnit 6 (`junit-bom:6.0.0`), Spring Boot Test / Security Test

---

## Структура проекта

```text
service_program_on_spring/
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
├── archive/                                  # Локальное хранилище архивов по гарантии
├── documents/uploads/documents/              # Загруженные документы и акты
├── images/
│   ├── details/                              # Изображения деталировок (узлов)
│   └── equipment/                            # Изображения оборудования
└── src/
    ├── main/
    │   ├── java/by/pavelkht/service_program_on_spring/
    │   │   ├── ServiceProgramOnSpringApplication.java
    │   │   ├── config/                       # SecurityConfiguration, StaticResourceConfig
    │   │   ├── database/
    │   │   │   ├── entity/                   # JPA-сущности и enum-статусы
    │   │   │   └── repository/               # Spring Data JPA репозитории
    │   │   ├── dto/                          # DTO веб-API и интеграции с 1С (one_c_integration)
    │   │   ├── http/
    │   │   │   ├── advice/                   # GlobalExceptionHandler
    │   │   │   ├── integration/onec/         # OneCIntegrationController (/api/1c/**)
    │   │   │   └── rest/                     # REST-контроллеры (/api/v1/**)
    │   │   ├── mapper/                       # Мапперы сущностей и DTO
    │   │   ├── service/                      # Бизнес-логика
    │   │   └── validator/                    # Кастомные валидаторы
    │   └── resources/
    │       ├── application.yaml              # Конфигурация БД, порта, путей хранения, логирования
    │       ├── db/changelog/                 # Liquibase-миграции (схема и тестовые данные)
    │       └── static/                       # Веб-интерфейс: login, dashboard, admin, 1c-simulator
    └── test/                                 # Модульные и контекстные тесты
```

---

## База данных и статусы

Схема БД разворачивается миграцией `src/main/resources/db/changelog/db.changelog-1.0.sql`:

- `user_list` — пользователи (`USER`, `ADMIN`), реквизиты (ИНН, КПП, юр. адрес) и `onec_guid`.
- `equipment_list` — иерархическое дерево категорий и моделей оборудования (`parent_id`, `sort_order`).
- `node_list`, `node_equipment`, `node_parts` — деталировки (узлы), их привязка к оборудованию и позициям запчастей на схеме (`scheme_number`).
- `part_list` — справочник запчастей (артикул, наименование, цена, статус наличия).
- `cart` — корзина пользователя.
- `order_list`, `order_part_list`, `order_warranty` — заказы (`PAID` / `WARRANTY`), их состав и данные гарантийных заявок.
- `warranty_report` — сводные гарантийные отчёты (акты) за период.

### Статусы обработки заказов (`OrderProcessingStatus`)
`NEW` → `UPLOADED` → `UNDER_REVIEW` → `WARRANTY_APPROVED` / `WARRANTY_DENIED` / `WAITING_PAYMENT` → `PAID` → `IN_ASSEMBLY` → `SHIPPED` → `COMPLETED` / `CANCELED`.

### Статусы гарантийных отчётов (`ReportStatus`)
`NEW` → `CREATED` → `ACCEPT_TO_REVIEW` → `APPROVED` / `REJECTED` → `PAID`.

---

## Безопасность

Конфигурация описана в `SecurityConfiguration`:
- Аутентификация через стандартную форму (`/login.html`, обработка POST `/login`, выход `/logout`).
- Пароли хранятся в хешированном виде (`BCryptPasswordEncoder`).
- CSRF-защита для основного контура через `CookieCsrfTokenRepository.withHttpOnlyFalse()`.
- Ролевой доступ:
  - Открытые ресурсы: `/login.html`, `/1c-simulator.html`, `/api/v1/login`, `/api/v1/csrf`, `/images/**`, `/swagger-ui/**`, `/v3/api-docs/**`.
  - Только `ADMIN`: `/admin.html`, `/api/v1/admin/**`.
  - Остальные маршруты требуют аутентификации.
- Эндпоинты интеграции `/api/1c/**` вынесены в отдельную цепочку фильтров (`@Order(1)`) с отключённым CSRF и открытым доступом (для отладки и работы эмулятора; при промышленной эксплуатации рекомендуется закрыть их токеном/mTLS/сетевыми правилами).

---

## API и интеграция с 1С

### Пользовательское и админское API (`/api/v1`)
- `CategoryController` (`/api/v1/category`, `/api/v1/getNodes/{equipmentId}`, `/api/v1/getNodeParts/{nodeId}`) — каталог и деталировки.
- `CartController` (`/api/v1/cart/**`) — добавление, уменьшение и удаление позиций корзины.
- `OrdersController` (`/api/v1/orders/paid`, `/api/v1/orders/warranty`) — оформление платных и гарантийных заказов.
- `AccountController` (`/api/v1/account/**`) — список заказов, скачивание акта отказа в гарантии, работа с гарантийными отчётами.
- `ProfileController` (`/api/v1/profile/**`) — просмотр и обновление профиля, смена пароля.
- `UserController` (`/api/v1/csrf`, `/api/v1/auth/is-admin`) — CSRF-токен и проверка прав администратора.
- `AdminController` (`/api/v1/admin/**`) — управление каталогом, узлами, запчастями и пользователями.

### Интеграционное API 1С (`/api/1c`)
- `GET /api/1c/orders/new`, `POST /api/1c/orders/ack` — получение новых заказов и подтверждение загрузки.
- `POST /api/1c/orders/{orderId}/shipping` — обновление данных доставки.
- `POST /api/1c/orders/{orderId}/repair-cost` — передача стоимости ремонта.
- `POST /api/1c/orders/{orderId}/warranty-rejection` — отказ в гарантии с прикреплением файла акта (`multipart/form-data`).
- `GET /api/1c/acts/new`, `POST /api/1c/acts/ack`, `POST /api/1c/acts/{actId}/approve` — обмен и утверждение гарантийных отчётов.
- `POST /api/1c/parts/batch` — пакетное обновление запчастей.
- `POST /api/1c/clients`, `GET /api/1c/clients/new`, `POST /api/1c/clients/ack` — синхронизация контрагентов.

> После запуска интерактивная спецификация доступна в Swagger UI: `http://localhost:8081/swagger-ui/index.html`.

---

## Настройка и запуск

### 1. Предварительные требования
- **JDK 17** (или совместимая версия)
- **PostgreSQL** (запущенный экземпляр с базой данных `service_database`)

### 2. Конфигурация (`src/main/resources/application.yaml`)
Перед запуском проверьте параметры подключения к БД и локальные пути хранения файлов:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/service_database
    username: postgres
    password: admin

app:
  storage:
    warranty-archives-path: C:\Users\Rich\Desktop\service_program_on_spring\archive
    documents-dir: C:/Users/Rich/Desktop/service_program_on_spring/documents/uploads/documents/
  image:
    bucket: C:\Users\Rich\IdeaProjects\service_program_on_spring\images
    details:
      bucket: C:\Users\Rich\Desktop\service_program_on_spring\images\details
    equipment:
      bucket: C:\Users\Rich\Desktop\service_program_on_spring\images\equipment

server:
  port: 8081
```

> **Примечание:** В `application.yaml` прописаны абсолютные пути Windows. При запуске в другом окружении обновите пути в секции `app.storage` и `app.image` под вашу файловую систему.

### 3. Запуск приложения

На Windows:
```bat
gradlew.bat bootRun
```

На Linux / macOS:
```bash
./gradlew bootRun
```

При старте Liquibase автоматически применит `db.changelog-1.0.sql` (структура таблиц) и `db.changelog-2.0.sql` (тестовые данные: пользователи `admin`, `alex`, `olga`, `dmitry`, `kate`, запчасти, оборудование, заказы).

### 4. Запуск тестов

```bat
gradlew.bat test
```

### 5. Основные страницы после запуска

- Вход в систему: `http://localhost:8081/login.html`
- Каталог и личный кабинет: `http://localhost:8081/dashboard.html`
- Панель администратора: `http://localhost:8081/admin.html`
- Эмулятор 1С: `http://localhost:8081/1c-simulator.html`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`

---

## Лицензия

Проект распространяется под лицензией **Apache License 2.0** — подробности см. в файле [LICENSE](LICENSE).
