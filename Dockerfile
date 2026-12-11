FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/banking-transaction-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 7777

HEALTHCHECK --interval=30s \
            --timeout=5s \
            --start-period=60s \
            --retries=3 \
            CMD curl -f http://localhost:7777/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]