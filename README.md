# Accounts Service

Часть проекта Mini Bank: микросервис клиентов, счетов и операций по счетам. Работает вместе с [Transfers Service](https://github.com/likon9/transfer-service).

## Ключевые моменты

- Клиенты: создание, получение, частичное обновление
- Счета: открытие в BYN, USD или EUR, блокировка, закрытие (только с нулевым балансом), список с фильтрами
- Выписка по счёту: фильтры по периоду и типу операции, пагинация
- Внутренние эндпоинты списания, зачисления и компенсации для Transfers Service, идемпотентные по `transferId`
- Баланс защищён оптимистичной блокировкой, деньги хранятся как `NUMERIC(19,4)`
- Документация API в Swagger UI

## Стек

Java 17, Spring Boot, Spring Data JPA, PostgreSQL, MapStruct, Lombok, Swagger (springdoc-openapi)

## Реализованы эндпоинты

Базовый путь: `/api/v1`

| Метод | Путь | Описание |
|---|---|---|
| POST | `/customers` | создать клиента |
| GET | `/customers/{customerId}` | получить клиента |
| PATCH | `/customers/{customerId}` | частично обновить клиента |
| POST | `/customers/{customerId}/accounts` | открыть счёт |
| GET | `/customers/{customerId}/accounts` | список счетов клиента (фильтры `status`, `currency`) |
| GET | `/accounts/{accountId}` | получить счёт и баланс |
| POST | `/accounts/{accountId}/block` | заблокировать счёт |
| POST | `/accounts/{accountId}/close` | закрыть счёт |
| GET | `/accounts/{accountId}/transactions` | выписка по счёту (фильтры `from`, `to`, `type`, пагинация) |
| POST | `/internal/accounts/{accountId}/debit` | списание (внутренний, для Transfers Service) |
| POST | `/internal/accounts/{accountId}/credit` | зачисление (внутренний, для Transfers Service) |
| POST | `/internal/accounts/{accountId}/reverse` | компенсация операции (внутренний, для Transfers Service) |

