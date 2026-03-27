FROM eclipse-temurin:17-jre
WORKDIR /app
COPY sentinel-dashboard-1.8.6.jar sentinel-dashboard.jar
EXPOSE 8858
ENTRYPOINT ["java", "-Dserver.port=8858", "-jar", "sentinel-dashboard.jar"]
