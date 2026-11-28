
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY target/attendance-service-0.0.1-SNAPSHOT.war app.war

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.war"]
