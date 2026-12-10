FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/banking-transaction-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 7777

ENTRYPOINT ["java", "-jar", "app.jar"]