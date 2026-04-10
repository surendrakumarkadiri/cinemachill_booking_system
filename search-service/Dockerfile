FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY common-lib common-lib
COPY api-gateway api-gateway
COPY user-service user-service
COPY event-service event-service
COPY search-service search-service
COPY booking-service booking-service
COPY payment-service payment-service
COPY notification-service notification-service
RUN mvn -pl search-service -am -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/search-service/target/search-service-0.1.0.jar ./search-service.jar
ENTRYPOINT ["java", "-jar", "/app/search-service.jar"]
