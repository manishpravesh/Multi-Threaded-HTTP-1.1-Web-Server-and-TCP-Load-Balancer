FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY server/pom.xml server/pom.xml
COPY loadbalancer/pom.xml loadbalancer/pom.xml
COPY loadbalancer/src loadbalancer/src

RUN mvn -pl loadbalancer -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/loadbalancer/target/loadbalancer-1.0-SNAPSHOT.jar loadbalancer.jar
COPY loadbalancer/backends.json backends.json

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "loadbalancer.jar"]
