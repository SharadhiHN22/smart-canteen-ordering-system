# Build stage
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Non-secret PostgreSQL & server defaults (pass DB_PASSWORD and JWT_SECRET at runtime)
ENV DB_HOST=postgres \
    DB_PORT=5432 \
    DB_NAME=smart_canteen \
    DB_USERNAME=postgres \
    PORT=8080

EXPOSE 8080

COPY --from=build /app/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
