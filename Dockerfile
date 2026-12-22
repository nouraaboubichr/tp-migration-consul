FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY client/pom.xml client/pom.xml
COPY car/pom.xml car/pom.xml
COPY gateway/pom.xml gateway/pom.xml
COPY client/src client/src
COPY car/src car/src
COPY gateway/src gateway/src
ARG MODULE
RUN mvn -B -pl "${MODULE}" -am -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG MODULE
COPY --from=build /build/${MODULE}/target/${MODULE}-1.0.0.jar /app/app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
