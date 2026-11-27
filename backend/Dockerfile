FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN useradd --create-home --uid 1001 appuser

COPY --from=build /workspace/target/bgstock-0.0.1-SNAPSHOT.jar app.jar

ENV PORT=8080

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
