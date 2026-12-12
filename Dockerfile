# Backend Spring Boot du CAR-HMS : construction avec Gradle (JDK 21), exécution sur un JRE 21.
FROM eclipse-temurin:21-jdk AS construction
WORKDIR /src
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew --no-daemon -q dependencies > /dev/null
COPY src src
RUN ./gradlew --no-daemon bootJar -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system carhms
COPY --from=construction /src/build/libs/*.jar app.jar
USER carhms
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
