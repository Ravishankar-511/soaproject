FROM eclipse-temurin:25-jre

WORKDIR /app

COPY target/gateway-0.0.1-SNAPSHOT.war app.war

EXPOSE 8092

ENTRYPOINT ["java", "-jar", "app.war"]