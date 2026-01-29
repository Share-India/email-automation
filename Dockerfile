# --- Stage 1: Build the JAR ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy Project Config and Source
COPY pom.xml .
COPY src ./src

# Build the JAR (Skip tests to speed up)
RUN mvn clean package -DskipTests

# --- Stage 2: Create the Runtime Image ---
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built JAR from Stage 1
COPY --from=build /app/target/email-automation-1.0-SNAPSHOT.jar app.jar

# Copy required external files from the *context* (your project folder)
# We copy them here directly so they exist in the final image
COPY ["Copy of Marine Open  STOP Active Policy.xls", "/app/"]
COPY ["Copy of Marine Monthly declaration format.xlsx", "/app/"]
COPY ["pic.png", "/app/"]

# Expose directory for volume mounting
VOLUME /app

# Command to run
ENTRYPOINT ["java", "-jar", "app.jar"]

