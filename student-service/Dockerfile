
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY target/student-service-0.0.1-SNAPSHOT.war app.war

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.war"]
