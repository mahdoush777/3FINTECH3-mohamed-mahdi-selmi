# Le .jar est construit et teste par Maven avant : l'image ne contient que Java et l'application.
FROM eclipse-temurin:17-jre

WORKDIR /app
RUN useradd --system --no-create-home spring
COPY target/backend-*.jar app.jar
USER spring

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
