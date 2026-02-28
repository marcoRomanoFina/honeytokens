# Dockerfile para la CLI 

# ETAPA 1: Construir
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# ETAPA 2: Correr
FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app
# Copiamos el jar generado
COPY --from=build /app/target/*.jar app.jar


ENTRYPOINT ["java", "-jar", "app.jar"]