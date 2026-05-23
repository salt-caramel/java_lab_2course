FROM gradle:8-jdk21 AS build
WORKDIR /app

COPY ./OrderService OrderService
COPY ./gradle gradle
COPY ./build.gradle .
COPY ./gradlew .
COPY ./gradlew.bat .
COPY ./settings.gradle .

RUN chmod +x ./gradlew

RUN ./gradlew clean  :OrderService:bootJar --no-daemon
#RUN ./gradlew clean test :OrderService:bootJar --no-daemon

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=build /app/OrderService/build/libs/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]