# Лабораторна робота №8: Персистентність у Spring Boot: JPA, Hibernate, Flyway та сторінка коментарів користувача

## 📌 Мета роботи
Ознайомитися з принципами роботи з реляційними базами даних у Spring Boot на основі JPA/Hibernate[cite: 12]. Навчитися створювати сутності, описувати міжтабличні зв’язки (`@OneToMany`, `@ManyToOne`), застосовувати Spring Data Repository для виконання CRUD-операцій та керувати схемою БД через Flyway[cite: 12]. Закріпити трирівневу архітектуру веб-застосунку (`core` / `persistence` / `web`), перенести роботу з даними з JDBC на ORM та реалізувати сторінку коментарів конкретного користувача[cite: 12].

---

## 🛠 Технології та стек
* **Java 21**
* **Spring Boot / Spring MVC 3.3.4**
* **Spring Data JPA & Hibernate ORM**
* **Flyway** (версіонування та міграції схеми БД)
* **H2 Database** (вбудована БД у пам'яті)
* **Thymeleaf** (веб-шаблони, включно зі сторінкою коментарів користувача)
* **ArchUnit** (архітектурні тести модулів)
* **Maven** (багатомодульний проєкт: `core`, `persistence`, `web`)

---

## 📂 Структура проєкту
Архітектура поділена на три модулі з дотриманням меж шарів та портів/адаптерів:

| Модуль | Призначення | Зміни в ЛР №8 |
| :--- | :--- | :--- |
| **`core`** | Бізнес-логіка, доменні моделі, порти та сервіси[cite: 12]. | Додано `@Transactional` у сервіси та метод отримання коментарів користувача. |
| **`persistence`** | Доступ до даних[cite: 12]. | Додано `spring-boot-starter-data-jpa`, `h2`, `flyway-core`; створено `BookEntity`, `UserEntity`, `CommentEntity`, репозиторії, JPA-адаптери та міграцію `V1__init.sql`; видалено старий JDBC-код і `schema.sql`[cite: 13, 14, 18]. |
| **`web`** | Контролери, конфігурація та UI[cite: 12]. | Налаштовано JPA, Flyway та H2 Console; оновлено контролери; додано маршрут `/users/{id}/comments` і шаблон `user-comments.html`[cite: 13, 15, 18]. |

---

## 🚀 Виконані завдання та розширення (+20%)

1. **Інтеграція JPA/Hibernate та Flyway:**
   * Додано залежності `spring-boot-starter-data-jpa`, `h2` та `flyway-core` у `persistence/pom.xml`[cite: 13].
   * Налаштовано властивості JPA (`spring.jpa.hibernate.ddl-auto=none`, `spring.jpa.show-sql=true`, `spring.jpa.properties.hibernate.format_sql=true`) та Flyway (`spring.flyway.enabled=true`, `spring.flyway.locations=classpath:db/migration`)[cite: 13, 14].

2. **Сутності та міжтабличні зв’язки:**
   * Реалізовано `BookEntity`, `UserEntity` та `CommentEntity`[cite: 14].
   * Налаштовано `@OneToMany` та `@ManyToOne`, `CascadeType.ALL`, `FetchType.LAZY` і методи узгодження двосторонніх зв’язків[cite: 14, 15].

3. **Flyway-міграції та початкові дані:**
   * Створено міграцію `db/migration/V1__init.sql` зі схемою таблиць `books`, `users`, `comments`, зовнішніми ключами та стартовими тестовими даними[cite: 14, 15, 18].

4. **Репозиторії та адаптери персистентності:**
   * Створено `BookRepository`, `UserRepository` та `CommentRepository` (зокрема `findByUserId(Long userId)`)[cite: 14].
   * Реалізовано адаптери персистентності, щоб зберегти незалежність доменного шару `core`.

5. **Оновлення сервісів, контролерів та UI:**
   * Сервіси та контролери переведено на роботу через репозиторії/адаптери без прямого JDBC-коду[cite: 14, 15].
   * Додано маршрут `/users/{id}/comments` та шаблон `user-comments.html` із локалізацією[cite: 15, 18].

---

## 🖥 Перевірка роботи
1. **Збірка та архітектурні тести:** `mvn clean verify`
2. **Каталог книг:** `http://localhost:8080/books`
3. **Коментарі користувача:** `http://localhost:8080/users/2/comments`
4. **Консоль H2:** `http://localhost:8080/h2-console`
