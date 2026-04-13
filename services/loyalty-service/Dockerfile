# Loyalty-service
# Stage 1 - building app
FROM maven:3.8.6-eclipse-temurin-8 AS builder
WORKDIR /app

COPY pom.xml mvnw ./
COPY .mvn .mvn

RUN mvn dependency:go-offline -B

COPY src src

RUN mvn package -DskipTests -B

# Stage 2 - run app
FROM eclipse-temurin:8-jre-alpine

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

COPY --from=builder --chown=appuser:appgroup /app/target/*.jar app.jar
COPY --chown=appuser:appgroup wait-for-it.sh .

RUN apk add --no-cache bash && \
    rm -rf /var/cache/apk/* && \
    chmod +x wait-for-it.sh

USER appuser

EXPOSE 8085

ENTRYPOINT ["./wait-for-it.sh", "postgres:5432", "--", "java", "-jar", "app.jar"]