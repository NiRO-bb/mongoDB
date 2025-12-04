FROM maven:3.9.8-eclipse-temurin-21-alpine AS build

WORKDIR /app

COPY pom.xml .

COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/IPR_MongoDB-0.0.1-SNAPSHOT.jar /app/iprMongodb.jar

COPY --from=build /app/src/main/resources/ /app/resources/

ENTRYPOINT ["java", "-jar", "iprMongodb.jar"]
