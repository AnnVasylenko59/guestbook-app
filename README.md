# Лабораторна робота №9: Захист веб-застосунку та REST API за допомогою Spring Security

## 📌 Мета роботи
Освоїти механізми автентифікації та авторизації у веб-застосунках на базі Spring Security. Навчитися налаштовувати ланцюжок фільтрів безпеки (`SecurityFilterChain`), хешувати паролі через `BCryptPasswordEncoder`, реалізовувати власний `UserDetailsService` та реєстрацію користувачів, розмежовувати доступ за ролями (`USER`, `ADMIN`) для веб-інтерфейсу, контролерів і `/api/**`, а також обробляти помилки `401 Unauthorized` та `403 Forbidden`.

---

## 🛠 Технології та стек
* **Java 21** (компіляція модулів `core`, `persistence`, `web`)
* **Spring Boot / Spring MVC / Spring Security 3.3.4**
* **BCrypt (`BCryptPasswordEncoder`)** для безпечного зберігання паролів
* **Thymeleaf** та **Thymeleaf Extras Spring Security 6** для умовного рендерингу UI
* **Flyway** для міграцій БД та оновлення BCrypt-хешів користувачів
* **ArchUnit** для перевірки архітектурних обмежень між шарами
* **Maven** (багатомодульний проєкт: `core`, `persistence`, `web`)

---

## 📂 Структура проєкту
Архітектура проєкту дотримується поділу на три Maven-модулі з контролем залежностей через тести ArchUnit:

| Модуль | Призначення | Зміни в ЛР №9 |
| :--- | :--- | :--- |
| **`core`** | Бізнес-логіка, доменні моделі, порти та сервіси. | Додано `UserAccount`, `UserRepositoryPort` та `UserService` без залежностей від Spring/JPA. |
| **`persistence`** | Реалізація доступу до даних та міграції БД. | Додано адаптер `JpaUserAdapter` та міграцію `V2__update_users_bcrypt.sql` з BCrypt-хешами для `admin` і `anna_vasylenko`. |
| **`web`** | Контролери, конфігурація безпеки, шаблони та фільтри. | Додано `SecurityConfig`, `CustomUserDetailsService`, `AuthController`, `SecurityAuditListener`, сторінки `login.html`, `register.html`, `confirm.html`, `error/403.html` та оновлено `fragments/header.html`. |

---

## 🚀 Виконані завдання

1. **Конфігурація безпеки (`SecurityConfig`) та хешування паролів:**
   * Підключено `BCryptPasswordEncoder` і налаштовано `SecurityFilterChain` з `@EnableWebSecurity` та `@EnableMethodSecurity`.
   * Задано публічний доступ до статичних ресурсів і сторінок `/login`, `/register`, `/confirm`, `/403`, `/404`.
   * Обмежено доступ до `/h2-console/**`, `/api/**` та керування книгами (`/books/add` та змінні/захищені маршрути `/books/**`) виключно для ролі `ADMIN`, тоді як перегляд каталогу і робота з коментарями доступні ролям `USER` та `ADMIN`.

2. **Автентифікація, `UserDetailsService` та реєстрація (`AuthController`):**
   * Реалізовано `CustomUserDetailsService` через `UserService` та `JpaUserAdapter` для завантаження користувачів із БД і призначення ролей (`ROLE_USER`, `ROLE_ADMIN`).
   * Реалізовано сторінки входу (`/login`) і реєстрації (`/register`) з автоматичним хешуванням пароля при створенні нового користувача з роллю `USER` та генерацією коду підтвердження (`/confirm`).

3. **Обробка `401 Unauthorized` та `403 Forbidden`:**
   * Для запитів до `/api/**` налаштовано повернення статусу `401 Unauthorized` (`HttpStatusEntryPoint`) при відсутності автентифікації.
   * Для веб-запитів із недостатніми правами налаштовано `accessDeniedPage("/403")` та створено шаблон `templates/error/403.html`.

4. **Розмежування прав у UI (`fragments/header.html`) та архітектурні перевірки:**
   * Налаштовано відображення імені користувача та кнопки виходу (`POST /logout`) лише для автентифікованих користувачів, а кнопки «Додати книгу» — лише для ролі `ADMIN`.
   * Підтверджено проходження архітектурних тестів (`CoreArchitectureTest`, `RepositoryLocationTest`, `WebArchitectureTest`, `ControllerLocationTest`) та збірки `mvn clean package`.

---

## 🖥 Перевірка роботи
1. **Захист API (`GET http://localhost:8080/api/books`):** без авторизації повертається `401 Unauthorized`, під `ADMIN` (`Basic Auth`) — `200 OK` з JSON-списком книг.
2. **Автентифікація та реєстрація:** відкриття форм `/login` та `/register`, вхід під користувачами `anna_vasylenko` (`USER`) та `admin` (`ADMIN`), вихід на `/login?logout`.
3. **Авторизація та `403 Forbidden`:** під роллю `USER` у каталозі `/books` відсутня кнопка «Додати книгу», а перехід на `/books/add` відкриває сторінку `403 — Доступ заборонено`.
