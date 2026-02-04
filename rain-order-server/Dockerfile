# Build stage
FROM gradle:8.5-jdk21 AS build
WORKDIR /app

# Copy root gradle files
COPY build.gradle.kts settings.gradle.kts gradlew ./
COPY gradle ./gradle

# Copy common module
COPY rain-api-common ./rain-api-common

# Copy product API module (dependency)
COPY rain-product-server/rain-product-api ./rain-product-server/rain-product-api

# Copy order server module
COPY rain-order-server ./rain-order-server

# Download dependencies first (cached layer)
RUN ./gradlew :rain-order-server:dependencies --no-daemon || true

# Build application
RUN ./gradlew :rain-order-server:build -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy built jar from build stage
COPY --from=build /app/rain-order-server/build/libs/*.jar app.jar

# Expose port
EXPOSE 8083

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
