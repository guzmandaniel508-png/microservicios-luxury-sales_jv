FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY . .

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

# Copia la wallet exactamente igual que en ms-producto
COPY --from=builder /app/src/main/resources/wallet /app/wallet

# Exponemos el puerto propio de ms-ventas
EXPOSE 8085

ENTRYPOINT ["java","-jar","app.jar"]