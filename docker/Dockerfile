FROM gradle:8-jdk21 AS build
WORKDIR /app
COPY . .
RUN chmod +x ./gradlew

RUN ./gradlew clean  bootJar --no-daemon
#RUN ./gradlew clean test bootJar --no-daemon

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=build /app/build/libs/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]