# CampusBooking

Практическая работа «Архитектурный детектив» по дисциплине «Технологии и методы программирования».
Исходный проект — стартовый CampusBooking. В нём добавлены тип мероприятия HYBRID и второй источник расписания.

## Запуск

Нужен JDK 17. Maven ставить не обязательно: в проекте есть Maven Wrapper.

```bash
./mvnw test                                       # все тесты
./mvnw -q -DskipTests package
java -cp target/classes ru.edu.campus.App          # старый API расписания
java -cp target/classes ru.edu.campus.App modern   # новый API расписания
```

На Windows вместо `./mvnw` используется `mvnw.cmd`. Без Maven демо запускается через `sh scripts/run.sh [legacy|modern]` или `scripts\run.bat [legacy|modern]`.

## Выбранные паттерны

| Паттерн | Где | Зачем |
|---|---|---|
| Strategy | `policy/RoomSelectionPolicy` и `LecturePolicy`, `ExamPolicy`, `LabPolicy`, `HybridPolicy` | правила подбора аудитории для каждого типа мероприятия лежат в отдельных классах; новый тип добавляется в `RoomPolicies`, `BookingService` не меняется |
| Adapter | `schedule/TimetablePort`, `LegacyTimetableAdapter`, `ModernTimetableAdapter` | `BookingService` получает занятые интервалы через свой интерфейс и не знает формата сторонних API; источник выбирается в `App` |
| Observer | `event/BookingListener`, `ConsoleNotifier`, `BookingJournal` | уведомление и журнал подписываются на создание и отмену брони, сервис их не знает |

`ReceiptFormatter` оставлен без изменений: это одна строка стабильного формата, у неё нет вариантов, ради которых стоило бы вводить интерфейс.

## Структура

- `model` — записи предметной области;
- `policy` — правила подбора аудиторий;
- `schedule` — интерфейс расписания и адаптеры к двум внешним API;
- `event` — подписчики на события бронирования;
- `external` — сторонние API, не изменялись;
- `service/BookingService` — оформление брони: выбор правила, проверка занятости, выбор минимальной свободной аудитории.

## Тесты

35 тестов: 9 исходных в `BookingServiceTest` (не изменялись) и 26 новых.

- `RoomPolicyTest` — HYBRID и подключение нового правила;
- `TimetableSourceTest` — одинаковый выбор аудитории при старом и новом API, конфликты с расписанием;
- `LegacyTimetableAdapterTest` — разбор строк старого API и ошибки формата;
- `BookingListenerTest` — подписчики на события.
