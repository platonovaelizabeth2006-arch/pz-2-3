# RunStore — PostgreSQL у Docker та Spring Data JPA (Заняття 2.1)

Продовження проєкту `runstore`: перехід зі сховища в пам'яті на реляційну базу даних PostgreSQL із збереженням архітектури DIP (`GearRepository` + `JpaGearRepositoryAdapter` з `@Primary` та `InMemoryGearRepository` під `@Profile("inmemory")`).

## Що реалізовано
1. `docker-compose.yml` із `postgres:16-alpine`, healthcheck та іменованим томом `runstore-pgdata`.
2. JPA-сутність `RunningGear` (`@Entity`, `@Table`, `@ElementCollection`, `@OrderColumn`) та вбудовуваний тип `SpecItem` (`@Embeddable`).
3. Пошук і фільтрація (`category`, `minPrice`, `maxPrice`, `q`) + ендпоінт унікальних категорій `GET /api/gear/categories`.
4. Транзакційний сервіс (`@Transactional(readOnly = true)`) із матеріалізацією колекцій (`List.copyOf`) для запобігання `LazyInitializationException` при `open-in-view: false`.
5. Автономні інтеграційні тести проти реального PostgreSQL через Testcontainers (`@ServiceConnection`).

## Запуск
```bash
docker compose up -d
./mvnw spring-boot:run
```

## Запуск тестів (потрібен запущений Docker)
```bash
./mvnw test
```
