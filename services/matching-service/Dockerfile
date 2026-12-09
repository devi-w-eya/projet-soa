# Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
WORKDIR /build/services/matching-service
RUN mvn -f /build/pom.xml clean install -pl services/matching-service -am -DskipTests

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/services/matching-service/target/matching-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 9090 8086
ENTRYPOINT ["java", "-jar", "app.jar"]
