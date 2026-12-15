# One image for the whole application: Spring Boot serves the API and the built frontend.

FROM node:24-alpine AS front
WORKDIR /front
COPY src/front/package.json src/front/package-lock.json ./
RUN npm ci
COPY src/front/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-25 AS back
WORKDIR /back
COPY src/back/pom.xml ./
RUN mvn -B dependency:go-offline
COPY src/back/src ./src
COPY --from=front /front/build/client ./src/main/resources/static
RUN mvn -B package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=back /back/target/flights-*.jar app.jar
USER 1000
EXPOSE 8080
# The heap follows the memory limit given to the container.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=50", "-XX:+UseSerialGC", "-jar", "app.jar"]
