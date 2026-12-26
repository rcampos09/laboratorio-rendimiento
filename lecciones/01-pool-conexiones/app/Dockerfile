# Se compila en la arquitectura del que construye; el jar sirve para amd64 y arm64
FROM --platform=$BUILDPLATFORM maven:3.9.16-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN adduser -D lab
USER lab
COPY --from=build /src/target/app.jar /app.jar
# Mismo código en las dos imágenes: solo cambia cuándo se devuelve la conexión
ARG CON_FALLO=true
ENV LLAMADA_DENTRO_DE_TRANSACCION=${CON_FALLO}
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app.jar"]
