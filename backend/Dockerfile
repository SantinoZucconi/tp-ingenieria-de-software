FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /home/app

COPY . .

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre AS deploy
WORKDIR /home/app
COPY --from=build /home/app/target/RoloF5-0.0.1-SNAPSHOT.jar /home/app/RoloF5-0.0.1-SNAPSHOT.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/home/app/RoloF5-0.0.1-SNAPSHOT.jar"]