# Use a supported Java 17 image
FROM eclipse-temurin:17-jdk-focal
WORKDIR /app
# This line expects the JAR to exist in the target folder
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
