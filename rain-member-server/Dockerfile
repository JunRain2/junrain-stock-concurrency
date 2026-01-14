# Build stage
FROM gradle:8.5-jdk21 AS build
WORKDIR /app

# Copy root gradle files
COPY build.gradle.kts settings.gradle.kts gradlew ./
COPY gradle ./gradle

# Copy common module
COPY rain-api-common ./rain-api-common

# Copy member server module
COPY rain-member-server ./rain-member-server

# Download dependencies first (cached layer)
RUN ./gradlew :rain-member-server:dependencies --no-daemon || true

# Build application
RUN ./gradlew :rain-member-server:build -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

# Create config directory
RUN mkdir -p /app/config

# Copy built jar from build stage
COPY --from=build /app/rain-member-server/build/libs/*.jar app.jar

# Expose port
EXPOSE 8082

# Run application with external config location
ENTRYPOINT ["java", "-jar", "/app/app.jar", "--spring.config.location=classpath:/application.yml,file:/app/config/application.yml"]
