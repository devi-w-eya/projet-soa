FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
WORKDIR /build/services/catalogue-service
RUN mvn -f /build/pom.xml clean install -pl services/catalogue-service -am -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/services/catalogue-service/target/catalogue-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
