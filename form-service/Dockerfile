# Stage 1: Build with Maven
FROM maven:3-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy chỉ các file phụ thuộc để cache tốt
COPY pom.xml . 
COPY .mvn .mvn
COPY mvnw .

# Download dependencies offline
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build project
RUN mvn clean package -DskipTests -U

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy jar bất kỳ từ stage builder, đổi tên thành app.jar
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8086
ENTRYPOINT ["java", "-jar", "app.jar"]
