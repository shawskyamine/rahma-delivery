FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY inventory-service/target/inventory-service.jar app.jar

EXPOSE 8083
HEALTHCHECK --interval=15s --timeout=5s --start-period=15s --retries=10 \
  CMD wget -qO- http://127.0.0.1:8083/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]