FROM gradle:8-jdk21 AS build
WORKDIR /app

COPY ./StorageService StorageService
COPY ./gradle gradle
COPY ./build.gradle .
COPY ./gradlew .
COPY ./gradlew.bat .
COPY ./settings.gradle .

RUN chmod +x ./gradlew

RUN ./gradlew clean  :StorageService:bootJar --no-daemon
#RUN ./gradlew clean test :StorageService:bootJar --no-daemon

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=build /app/StorageService/build/libs/*.jar /app/app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]