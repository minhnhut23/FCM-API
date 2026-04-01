# --- Stage 1: Build Stage ---
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

# 1. Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 2. Build ứng dụng
COPY src ./src
RUN mvn clean package -DskipTests -U

# --- Stage 2: Runtime Stage ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Tạo User riêng để chạy App (Security Best Practice)
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy file jar từ builder stage
COPY --from=builder /app/target/*.jar app.jar

# Biến môi trường mặc định cho JVM (Có thể ghi đè từ docker-compose)
# -XX:+UseSerialGC: Tiết kiệm RAM nhất cho Microservices nhỏ
# -XX:TieredStopAtLevel=1: Khởi động nhanh, tốn ít bộ nhớ JIT
ENV JAVA_OPTS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xms128m -Xmx256m"

# Port sẽ được chỉ định tùy theo service, nhưng bên trong container có thể để chung 8080 
# để dễ quản lý trong Network nội bộ
EXPOSE 8087

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]