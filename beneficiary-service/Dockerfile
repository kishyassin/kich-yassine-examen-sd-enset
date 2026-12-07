FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY discovery-service/pom.xml discovery-service/pom.xml
COPY config-service/pom.xml config-service/pom.xml
COPY gateway-service/pom.xml gateway-service/pom.xml
COPY beneficiary-service/pom.xml beneficiary-service/pom.xml
COPY transfer-service/pom.xml transfer-service/pom.xml
COPY chat-bot-service/pom.xml chat-bot-service/pom.xml
COPY beneficiary-service/src beneficiary-service/src
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -pl beneficiary-service -am package -DskipTests

FROM amazoncorretto:17-alpine
WORKDIR /app
COPY --from=build /app/beneficiary-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
