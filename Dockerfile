FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline
COPY src/ src/
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/ecommerce-platform-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 9880
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
