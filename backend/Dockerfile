# --- Build stage ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Dependencies first so they're cached separately from source changes
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests -B

# --- Run stage ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Never run the app as root inside the container
RUN addgroup -S app && adduser -S app -G app

COPY --from=build /app/target/erc-portal-*.jar app.jar

# Matches the default UPLOAD_DIR expectation - mount a real volume here in
# production (see docker-compose.yml / application-prod.yml, Phase 13).
RUN mkdir -p /var/lib/erc-portal/uploads && chown -R app:app /var/lib/erc-portal /app

USER app
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget -qO- http://localhost:8080/api/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
