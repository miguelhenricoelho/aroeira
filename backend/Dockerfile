# Etapa 1: compila com o JDK 25 (os testes rodam no CI, não aqui).
FROM eclipse-temurin:25-jdk AS construcao
RUN apt-get update && apt-get install -y --no-install-recommends unzip && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q package -DskipTests

# Etapa 2: só o JRE e o .jar, rodando com um usuário sem privilégios.
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 1001 aroeira
COPY --from=construcao /app/target/fila-1.0.0.jar app.jar
USER aroeira
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
