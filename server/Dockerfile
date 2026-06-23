FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY server/pom.xml server/pom.xml
COPY loadbalancer/pom.xml loadbalancer/pom.xml
COPY server/src server/src

RUN mvn -pl server -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/server/target/server-1.0-SNAPSHOT.jar server.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "server.jar"]
