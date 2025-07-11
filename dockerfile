# ---- Build Stage ----
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# ---- Run Stage ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/queryTrack-0.0.1-SNAPSHOT.jar app.jar

# Expose port (same as your Spring Boot app runs on)
EXPOSE 8080

# Set environment variables with default values
ENV APP_ENV=local
ENV DB_URL=jdbc:postgresql://host.docker.internal:5432/queryTrack
ENV DB_USERNAME=postgres
ENV DB_PASSWORD=postgres
ENV SECRET_KEY=
ENV ISSUER=queryTrack-backend

# Run the JAR
ENTRYPOINT ["java", "-jar", "app.jar"]
