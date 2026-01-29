FROM eclipse-temurin:17-jdk AS build

WORKDIR /workspace
COPY api-server/ api-server/

WORKDIR /workspace/api-server
RUN ./gradlew :reservation-api:bootJar --no-daemon

FROM eclipse-temurin:17-jre

WORKDIR /app
COPY --from=build /workspace/api-server/reservation-api/build/libs/*.jar /app/app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
