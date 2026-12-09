
# ---------- Stage 1: Build the JAR ----------
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace

# Copy the entire project because Auth depends on the root pom.xml
COPY . .

# Build only Auth Service and its required Maven modules
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -pl services/auth-service -am -DskipTests package


# ---------- Stage 2: Runtime image ----------
FROM eclipse-temurin:17-jre-alpine

# Create a non-root user
RUN addgroup -S app && adduser -S app -G app

WORKDIR /app

# Copy the generated JAR
COPY --from=build /workspace/services/auth-service/target/*.jar app.jar

# Run as non-root user
USER app

# Auth Service port
EXPOSE 8081

# Start the application
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
