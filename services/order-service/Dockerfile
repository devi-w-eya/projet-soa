FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY contracts contracts
WORKDIR /workspace/services/order-service
COPY services/order-service/pom.xml .
RUN mvn -B -q dependency:go-offline
COPY services/order-service/src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
COPY --from=build /workspace/services/order-service/target/app.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]