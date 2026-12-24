FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# Cap heap to stay within Render free tier 512 MB container limit.
ENTRYPOINT ["sh", "-c", "java -Xmx256m -Xms64m -XX:+UseSerialGC -jar app.jar"]
