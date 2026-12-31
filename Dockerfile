FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN sh mvnw -B package -DskipTests

FROM eclipse-temurin:21-jre
COPY --from=build /app/target/*.jar /app.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]