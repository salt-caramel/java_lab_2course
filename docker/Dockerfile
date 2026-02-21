FROM gradle:8-jdk21
WORKDIR /app
COPY . .
RUN gradle test
RUN gradle build

CMD ["java",  "-jar", "build/libs/is-tech-1.0-SNAPSHOT.jar"]