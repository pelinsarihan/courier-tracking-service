FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
COPY domain/pom.xml domain/
COPY application/pom.xml application/
COPY infrastructure/pom.xml infrastructure/
RUN mvn -B dependency:go-offline

COPY . .
RUN mvn -B clean install -DskipTests \
 && mvn -B -pl infrastructure package spring-boot:repackage -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app

RUN groupadd --system courier && useradd --system --gid courier courier
USER courier

COPY --from=build /app/infrastructure/target/infrastructure-1.0.0.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
