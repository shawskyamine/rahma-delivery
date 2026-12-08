FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY donation-service/target/donation-service.jar app.jar

EXPOSE 8082
HEALTHCHECK --interval=15s --timeout=5s --start-period=15s --retries=10 \
  CMD wget -qO- http://127.0.0.1:8082/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]