# ---- Etapa 1: COMPILAR (Maven + Java 17) ----
FROM maven:3.9-eclipse-temurin-17 AS construccion
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q compile dependency:copy-dependencies -DincludeScope=runtime

# ---- Etapa 2: EJECUTAR (imagen pequeña, solo Java) ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=construccion /app/target/classes ./classes
COPY --from=construccion /app/target/dependency ./dependency
CMD ["java", "-cp", "classes:dependency/*", "es.udit.chat.ServidorWebSocket"]
