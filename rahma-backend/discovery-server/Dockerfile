# ---------- Build stage ----------
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace

COPY pom.xml ./
COPY common-lib ./common-lib
COPY discovery-server ./discovery-server
COPY api-gateway ./api-gateway

RUN apk add --no-cache maven && \
  mvn -q -B -N install && \
  mvn -q -B -pl common-lib install && \
  mvn -q -B -pl discovery-server package -DskipTests

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/discovery-server/target/discovery-server.jar app.jar

EXPOSE 8761
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=10 \
  CMD wget -qO- http://127.0.0.1:8761/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]