# Практичне заняття 1.5 — Book API

**Дисципліна:** Розробка застосунків на Spring Boot  
**Модуль 1:** Spring Boot без бази даних  
**Тема:** покриття власної сутності тестами та обробка помилок.

## Мета роботи

Реалізувати CRUD для сутності `Book` (книга), ізолювати бізнес-логіку модульними тестами Mockito, перевірити HTTP-контракт контролера за допомогою `@WebMvcTest` та `MockMvc`, реалізувати валідацію DTO і єдиний формат відповідей для передбачених помилок 400/404.

Предметна область — книги (`Book`), вона відрізняється від товарів еталонного прикладу. Сутність має повний CRUD, шари web / service / repository / domain і DTO.

## Технології та структура

Java 21, Spring Boot 3.4.5, Maven, Jakarta Bean Validation, JUnit 5, Mockito, AssertJ, MockMvc. База даних не використовується: записи зберігаються в пам'яті та зникають після перезапуску.

```text
src/main/java/ua/edu/pz15/book/
├── BookApplication.java
├── domain/Book.java
├── dto/BookRequest.java, BookSummaryDto.java, BookDetailsDto.java
├── repository/BookRepository.java, InMemoryBookRepository.java
├── service/BookService.java, BookServiceImpl.java,
│   BookMapper.java, BookNotFoundException.java
└── web/BookController.java
    └── error/ErrorResponse.java, GlobalExceptionHandler.java
src/test/java/ua/edu/pz15/book/
├── service/BookServiceImplTest.java
├── web/BookControllerTest.java
└── repository/InMemoryBookRepositoryTest.java
```

## HTTP API

| Метод | Шлях | Призначення | Статуси |
|---|---|---|---|
| GET | `/api/books` | Отримати список | 200 |
| GET | `/api/books/{id}` | Отримати деталі | 200, 404 |
| POST | `/api/books` | Створити книгу | 201, 400 |
| PUT | `/api/books/{id}` | Оновити книгу | 200, 400, 404 |
| DELETE | `/api/books/{id}` | Видалити книгу | 204, 404 |

Приклад коректного JSON для POST/PUT:

```json
{"title":"Dune","author":"Frank Herbert","pages":412}
```

Назва та автор обов'язкові й не можуть бути порожніми (`@NotBlank`). Кількість сторінок обов'язкова (`@NotNull`) і має бути більшою за нуль (`@Positive`). У контролері використано `@Valid`. Ідентифікатор призначається репозиторієм.

Приклад відповіді 404:

```json
{
  "status":404,
  "error":"Not Found",
  "message":"Book with id 99 not found",
  "details":[]
}
```

Приклад відповіді 400 (якщо кількість сторінок дорівнює нулю):

```json
{
  "status":400,
  "error":"Bad Request",
  "message":"Validation failed",
  "details":[{"field":"pages","message":"Pages must be positive"}]
}
```

`GlobalExceptionHandler` позначено `@RestControllerAdvice`. Він обробляє `BookNotFoundException`, помилки валідації, пошкоджений/відсутній JSON і неправильний тип ID. Виняток `BookNotFoundException` не містить `@ResponseStatus`.

## Запуск

Відкрити каталог із `pom.xml` у терміналі або IntelliJ IDEA. Установити JDK 21 та перевірити `java -version`.

Windows PowerShell:

```powershell
java -version
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Linux:

```bash
java -version
chmod +x mvnw
./mvnw test
./mvnw spring-boot:run
```

macOS (як у завданні):

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

Додані `mvnw` і `mvnw.cmd` — спрощені скрипти запуску Maven, а не офіційно згенерований Apache Maven Wrapper. Вони використовують встановлений `mvn` або завантажують Maven 3.9.9 у `.mvn/local` з Maven Central. Перший запуск вимагає інтернету для Maven і залежностей; Linux-скрипт потребує curl або wget та unzip. Якщо Maven уже встановлено, можна виконати безпосередньо `mvn test`. Перевірити, що `mvn -version` показує Java 21; за потреби налаштувати `JAVA_HOME`.

Після запуску сервера API доступне за адресою `http://localhost:8080/api/books`.

## Звіт: матриця тестових сценаріїв

Усі сценарії нижче реалізовано й фактично пройдено командою `.\mvnw.cmd test` під Java 21.

| Сценарій | Mockito: сервіс | MockMvc: контролер |
|---|---|---|
| Список записів | реалізовано | 200 + JSON |
| Порожній список | реалізовано | 200 + порожній масив |
| Деталі існуючого запису | реалізовано | 200 + поля DTO |
| Неіснуючий ID | виняток | 404 + структуроване тіло |
| Створення | save, призначений ID | 201 + Location + JSON |
| Оновлення | save, збереження ID | 200 + JSON |
| Оновлення неіснуючого | виняток, без save | 404 + message |
| Видалення | виклик репозиторію | 204 + порожнє тіло |
| Видалення неіснуючого | виняток | 404 + message |
| Невалідний POST | перевіряється на web-рівні | 400 + details |
| Невалідний PUT | перевіряється на web-рівні | 400 + details |
| Відсутнє поле pages | перевіряється на web-рівні | 400 + details |
| Некоректний JSON | перевіряється на web-рівні | 400 + details |
| Некоректний тип ID | перевіряється на web-рівні | 400 + details |

У `BookServiceImplTest` репозиторій і маппер підмінені через `mock()`. Використано `when`, `verify`, `assertThatThrownBy`, перевірки відсутності небажаних викликів. У `BookControllerTest` використано `@WebMvcTest`, `@MockBean`, `MockMvc`, `jsonPath`. Додатково `InMemoryBookRepositoryTest` перевіряє повний життєвий цикл записів у пам'яті.

**Реалізовано 24 тестові методи:** 9 модульних тестів сервісу, 14 MVC-тестів, 1 тест репозиторію.

### Непокриті сценарії та причини

- Повний HTTP end-to-end тест із реальним сервісом і репозиторієм: основна вимога заняття — ізольовані модульні та MVC slice-тести.
- Окремі тести справжнього маппера: прості перетворення record-полів; сервісні тести навмисно підміняють маппер згідно з критеріями.
- Одночасні запити, навантаження, безпека, збереження в БД: не входять до завдання. Атомарність складених операцій не гарантується.
- Інші HTTP-помилки за межами заданих 400/404 сутності (наприклад, 405, невідомі URL) не охоплено власним обробником.

### Результат прогону

Команда `.\mvnw.cmd test` виконана під Java 21.12.1:

```text
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Висновок

Підготовлено REST API книг, модульні та MVC-тести всіх п'яти CRUD-ендпоінтів, валідацію вхідних DTO й структуровані відповіді на передбачені помилки 400/404. Усі 24 тести зелені під Java 21.
