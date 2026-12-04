FROM eclipse-temurin:21
ARG JAR_FILE=build/libs/acebook-template-1.0-SNAPSHOT.jar
COPY ${JAR_FILE} /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]