
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY target/result-service-0.0.1-SNAPSHOT.war app.war

EXPOSE 8084

ENTRYPOINT ["java", "-jar", "app.war"]
