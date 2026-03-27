# Stage 1: build
FROM gradle:9.2-jdk25-alpine AS builder
WORKDIR /workspace/app

# Copy only wrapper + config files first (best cache layer)
COPY gradle/wrapper/ gradle/wrapper/
COPY gradlew ./
RUN chmod +x gradlew

# Copy dependency files
COPY build.gradle settings.gradle ./

# Download dependencies (cached if files don't change)
RUN ./gradlew dependencies --no-daemon

# Now copy source
COPY src ./src

# Build the fat jar
RUN ./gradlew clean bootJar --no-daemon --stacktrace

# Stage 2: runtime
FROM eclipse-temurin:25-jre-ubi10-minimal
WORKDIR /app

# Copy the built jar (Spring Boot usually names it *-boot.jar or projectName.jar)
COPY --from=builder /workspace/app/build/libs/*.jar app.jar

EXPOSE 8888

ENTRYPOINT ["java", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:+UseG1GC", \
    "-jar", "/app/app.jar"]