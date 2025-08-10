# Build stage with JDK 21
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests=false -Dapp.seed.enabled=false
RUN cp target/*.jar app.jar

# Run stage with JDK 21
FROM eclipse-temurin:21-jre
WORKDIR /opt/app
COPY --from=build /app/app.jar .
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","/opt/app/app.jar"]
