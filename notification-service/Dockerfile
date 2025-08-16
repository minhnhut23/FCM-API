# Stage 1: Build with better caching
FROM maven:3-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy ONLY dependency files first (better caching)
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Download dependencies (cached unless pom.xml changes)
RUN mvn dependency:go-offline -B

# Copy source code (changes frequently)
COPY src ./src

# Build application
RUN mvn clean package -DskipTests -U

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/notification-service-*.jar app.jar

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]