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

# Environment variables with container/k8s friendly defaults
ENV DB_HOST=mysql-service \
    DB_PORT=3306 \
    DB_NAME=smart_canteen \
    DB_USERNAME=root \
    DB_PASSWORD=root \
    PORT=8080

EXPOSE 8080

COPY --from=build /app/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
