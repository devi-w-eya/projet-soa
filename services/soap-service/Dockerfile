# ---------- Stage 1: build the jar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . .
# -pl = build only this module, -am = also build its parent pom
# the cache mount keeps downloaded libraries between builds (much faster rebuilds)
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -pl services/soap-service -am -DskipTests package

# ---------- Stage 2: small runtime image ----------
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /workspace/services/soap-service/target/*.jar app.jar
USER app
EXPOSE 8091
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]