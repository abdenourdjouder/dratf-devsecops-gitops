FROM maven:3.9.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17.0.13_11-jre-alpine
RUN addgroup -S platform && adduser -S -G platform platform
WORKDIR /app
COPY --from=build /workspace/target/ /workspace/target/
RUN cp "$(find /workspace/target -maxdepth 1 -name '*.jar' ! -name '*.jar.original' | head -n 1)" /app/app.jar   && rm -rf /workspace && chown platform:platform /app/app.jar
USER platform
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+UseContainerSupport"
HEALTHCHECK --interval=30s --timeout=3s --start-period=30s --retries=3 CMD wget -q -O /dev/null http://127.0.0.1:8080/actuator/health/liveness || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
