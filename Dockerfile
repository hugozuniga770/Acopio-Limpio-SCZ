# Render construye esta imagen (runtime: docker en render.yaml).
# Paso 1: compila el .jar con Maven. Paso 2: lo corre solo con Java (imagen más liviana).
FROM maven:3.9-eclipse-temurin-21 AS compilar
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=compilar /app/target/acopio-limpio-scz.jar app.jar
# El plan gratis de Render tiene 512 MB: se limita la memoria de Java para que entre.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
