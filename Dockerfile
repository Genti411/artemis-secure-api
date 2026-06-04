# Multi-stage build: compile with Maven+JDK, ship only the JRE + jar.
# No local Java/Maven needed on the host.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
# Cache dependencies first (re-resolved only when pom.xml changes).
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --create-home appuser
USER appuser
COPY --from=build /build/target/artemis-secure-api-1.0.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
