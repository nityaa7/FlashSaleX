FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY services/payment-service/pom.xml pom.xml
COPY services/payment-service/src src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/payment-service-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
