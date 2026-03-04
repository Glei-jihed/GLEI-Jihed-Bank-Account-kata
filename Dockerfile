FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace


COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -DskipTests dependency:go-offline


COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q clean verify


# Runtime stage (OpenShift-friendly)
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

ENV JAVA_OPTS="" \
    SPRING_PROFILES_ACTIVE=default \
    SERVER_PORT=8080

RUN mkdir -p /tmp && chmod 1777 /tmp

COPY --from=build /workspace/target/*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom -jar /app/app.jar"]