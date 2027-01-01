# Builds one service: docker build --build-arg SERVICE=claim-service .
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /app
COPY . .
RUN mvn -B -q -pl ${SERVICE} -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
ARG SERVICE
COPY --from=build /app/${SERVICE}/target/${SERVICE}.jar /app.jar
USER nobody
ENTRYPOINT ["java", "-jar", "/app.jar"]
