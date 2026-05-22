# 需先在本地执行: export JAVA_HOME=$(/usr/libexec/java_home -v 21) && mvn package -DskipTests
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/transfer-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
