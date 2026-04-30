FROM maven:3.9.9-eclipse-temurin-8 AS build

WORKDIR /workspace

COPY pom.xml ./
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:8-jre

ENV SPRING_PROFILES_ACTIVE=docker
ENV TZ=Asia/Shanghai

WORKDIR /app

COPY --from=build /workspace/target/personalized-recommendation-system-1.0.0.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
