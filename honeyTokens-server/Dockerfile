# --- ETAPA 1: COMPILACIÓN (Build) ---
# Usamos una imagen que tiene Maven y Java 17 para construir el proyecto
FROM maven:3.9.9-eclipse-temurin-21 AS build

# Establecemos la carpeta de trabajo dentro de Docker
WORKDIR /app

# Copiamos el archivo de configuración de Maven (pom.xml) y el código fuente
COPY pom.xml .
COPY src ./src

# Ejecutamos Maven para crear el .jar (saltando los tests para ir rápido)
RUN mvn clean package -DskipTests

# --- ETAPA 2: EJECUCIÓN (Run) ---
# Usamos una imagen liviana solo con Java para correr el programa
FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

# Copiamos SOLO el archivo .jar que se creó en la etapa anterior
# Esto hace que la imagen final sea muy liviana
COPY --from=build /app/target/*.jar app.jar

# Exponemos el puerto 8081 para que puedas conectarte
EXPOSE 8081

# El comando para arrancar el servidor
ENTRYPOINT ["java", "-jar", "app.jar"]