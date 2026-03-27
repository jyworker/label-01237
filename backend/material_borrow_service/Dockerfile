FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY settings.xml ./settings.xml
COPY pom.xml ./pom.xml
COPY material_common ./material_common
COPY material_service ./material_service
COPY material_borrow_service ./material_borrow_service
COPY material_gateway ./material_gateway
RUN mvn -s settings.xml -N install -DskipTests -q
RUN mvn -s settings.xml -pl material_common install -DskipTests -q
RUN mvn -s settings.xml -pl material_borrow_service package -DskipTests -q

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/material_borrow_service/target/*.jar app.jar
EXPOSE 8002
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]
