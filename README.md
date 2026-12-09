# Лабораторна робота №10: Обробка винятків, AOP та тестування у Spring Boot

## 📌 Мета роботи
Ознайомитися з механізмами обробки виняткових ситуацій у Spring Boot, організацією глобальних обробників помилок для REST-контролерів (`@RestControllerAdvice`) та MVC-контролерів (`@ControllerAdvice`), а також використанням аспектно-орієнтованого програмування (AOP) для логування та вимірювання часу виконання сервісних методів. Закріпити навички написання юніт-тестів для шару `core` (JUnit 5 + Mockito) та інтеграційних тестів веб-рівня (`Spring Boot Test` + `MockMvc`).

---

## 🛠 Технології та стек
* **Java 21** (компіляція модулів `core`, `persistence`, `web`)
* **Spring Boot / Spring MVC / Spring Security 3.3.4**
* **Spring AOP (`spring-boot-starter-aop`)** та **SLF4J** для прозорого логування та профілювання сервісного шару
* **JUnit 5** та **Mockito (`mockito-core`)** для ізольованих юніт-тестів бізнес-логіки
* **Spring Boot Test** та **MockMvc** для інтеграційного тестування обробки винятків на веб-рівні
* **ArchUnit** для контролю архітектурних обмежень між шарами
* **Maven** (багатомодульний проєкт: `core`, `persistence`, `web`)

---

## 📂 Структура проєкту
Архітектура проєкту зберігає поділ на три Maven-модулі з ізоляцією доменної логіки від веб-фреймворку:

| Модуль | Призначення | Зміни в ЛР №10 |
| :--- | :--- | :--- |
| **`core`** | Бізнес-логіка, доменні моделі, винятки, порти та сервіси. | Додано власні винятки (`InvalidCommentDeleteException`, `CommentTooOldException`, `BookNotFoundException`, `InvalidCommentTextException`), оновлено `CommentService` (`delete(...)`, `validateCommentText(...)`) та створено юніт-тести `CommentServiceTest`. |
| **`persistence`** | Реалізація доступу до даних та міграції БД. | Використовується наявна реалізація портів репозиторіїв (`CommentRepositoryPort`) без змін. |
| **`web`** | Контролери, глобальні обробники помилок, AOP-аспекти та тести. | Додано `GlobalApiExceptionHandler`, `MvcExceptionHandler`, аспекти `CommentServiceLoggingAspect` і `ServiceExecutionTimeAspect`, оновлено `CommentsController` (`POST /comments/delete`) та створено інтеграційний тест `CommentDeleteExceptionIT`. |

---

## 🚀 Виконані завдання

1. **Валідація та власні винятки у модулі `core` (`CommentService`):**
   * У пакеті `app.core.exception` створено доменні винятки `InvalidCommentDeleteException`, `CommentTooOldException`, `BookNotFoundException` та `InvalidCommentTextException`.
   * У `CommentService.delete(long bookId, long commentId, Instant createdAt)` реалізовано перевірку коректності ідентифікаторів (`bookId > 0`, `commentId > 0`), наявності `createdAt` та правила заборони видалення коментарів старше 24 годин перед викликом `repo.delete(bookId, commentId)`.
   * Додано сервісний метод `validateCommentText(String text)` для перевірки тексту коментаря на порожність і перевищення ліміту у 500 символів.

2. **Глобальна обробка помилок та інтеграція з контролером (`web`):**
   * Оновлено `CommentsController`: ендпоінт `POST /comments/delete` делегує перевірку та видалення в `commentService.delete(...)`.
   * Створено `GlobalApiExceptionHandler` (`@RestControllerAdvice`), який перехоплює доменні винятки, логує їх через SLF4J та повертає стандартизовану JSON-відповідь `{"error": "..."}` зі статусами `400 Bad Request` і `404 Not Found`.
   * Реалізовано `MvcExceptionHandler` (`@ControllerAdvice`) для HTML-контролерів із перенаправленням на сторінку помилки та передачею повідомлення через `RedirectAttributes`.

3. **AOP-аспекти для логування та вимірювання часу (`app.web.aop`):**
   * Підключено залежність `spring-boot-starter-aop` у `web/pom.xml`.
   * Реалізовано `CommentServiceLoggingAspect` (`@Around` на `CommentService.delete(..)`), який логує аргументи `bookId`, `commentId`, час виконання в мілісекундах та попередження при виникненні винятків без їх поглинання.
   * Реалізовано `ServiceExecutionTimeAspect` (`@Around("execution(* app.core.service..*(..))")`) для вимірювання часу виконання всіх методів сервісного шару.

4. **Юніт- та інтеграційне тестування:**
   * Написано юніт-тести `CommentServiceTest` (JUnit 5 + Mockito) із перевіркою викидання винятків, `verifyNoInteractions(repo)` при помилках та `verify(repo).delete(...)` при валідних даних.
   * Написано інтеграційний тест `CommentDeleteExceptionIT` (`@SpringBootTest`, `@AutoConfigureMockMvc`, `@MockBean`), що підтверджує перетворення `CommentTooOldException` на HTTP `400 Bad Request` із JSON `$.error`.

---

## 🖥 Перевірка роботи
1. **Некоректні параметри (`POST /comments/delete` з `bookId=0`):** повертається статус `400 Bad Request` і JSON `{"error": "Некоректні ідентифікатори bookId або commentId"}`.
2. **Видалення старого коментаря (> 24 годин):** повертається статус `400 Bad Request` і JSON `{"error": "Коментар створено більше ніж 24 години тому і не може бути видалений"}`.
3. **Валідне видалення коментаря (< 24 годин) та AOP-логи:** коментар видаляється з БД, а в консолі сервера фіксуються записи від `CommentServiceLoggingAspect` та `ServiceExecutionTimeAspect`.
4. **Автоматизовані тести (`mvn test`):** успішне проходження всіх юніт-, інтеграційних та архітектурних тестів (`BUILD SUCCESS`).
