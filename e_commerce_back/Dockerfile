FROM maven:3.9.3-eclipse-temurin-17 AS build

WORKDIR /app


COPY pom.xml .
COPY inventory-service/pom.xml inventory-service/
COPY order-service/pom.xml order-service/
COPY product-service/pom.xml product-service/
COPY user-service/pom.xml user-service/
RUN mvn dependency:go-offline

COPY . .

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY inventory-service/target/*.jar inventory-service.jar
COPY order-service/target/*.jar order-service.jar
COPY product-service/target/*.jar product-service.jar
COPY user-service/target/*.jar user-service.jar

EXPOSE 8081 8082 8083 8084

CMD ["java", "-jar", "inventory-service.jar"]
