# Stage 1: Build
FROM maven:3-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy only dependency-related files
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy the rest of the source
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests -U

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy the built jar
COPY --from=builder /app/target/api-gateway-*.jar app.jar

# Expose port 8080 for API Gateway
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]