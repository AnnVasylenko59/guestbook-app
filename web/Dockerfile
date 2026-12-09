# Етап 1: збірка багатомодульного проєкту
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /build

COPY pom.xml .
COPY core/pom.xml core/
COPY persistence/pom.xml persistence/
COPY web/pom.xml web/

COPY core/src core/src
COPY persistence/src persistence/src
COPY web/src web/src

RUN mvn clean package -pl web -am -DskipTests

# Етап 2: запуск застосунку
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /build/web/target/web-*.war app.war

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.war"]