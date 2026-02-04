# Build stage
FROM gradle:8.5-jdk21 AS build
WORKDIR /app

# Copy root gradle files
COPY build.gradle.kts settings.gradle.kts gradlew ./
COPY gradle ./gradle

# Copy common module
COPY rain-api-common ./rain-api-common

# Copy member API module (dependency)
COPY rain-member-server/rain-member-api ./rain-member-server/rain-member-api

# Copy product server modules
COPY rain-product-server ./rain-product-server

# Download dependencies first (cached layer)
RUN ./gradlew :rain-product-server:dependencies --no-daemon || true

# Build application
RUN ./gradlew :rain-product-server:build -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy built jar from build stage
COPY --from=build /app/rain-product-server/build/libs/*.jar app.jar

# Expose port
EXPOSE 8081

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]