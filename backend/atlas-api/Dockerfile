FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 --no-create-home atlas
COPY --from=build /workspace/target/atlas-api-0.0.1-SNAPSHOT.jar app.jar
RUN chown atlas:atlas app.jar
USER atlas
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
