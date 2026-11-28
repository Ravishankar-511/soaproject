
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY target/auth-service-0.0.1-SNAPSHOT.war app.war

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.war"]
