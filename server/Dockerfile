FROM eclipse-temurin:21-jre

WORKDIR /app

COPY artifact/ artifact/
COPY web/ web/
COPY server-all.jar server.jar

ENV WEB_DIR=/app/web
EXPOSE 8080

ENTRYPOINT ["java", "-Duser.timezone=UTC", "-jar", "server.jar"]
