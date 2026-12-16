# Imagem única para o Render: o front em React vai dentro do .jar do Spring Boot,
# e o mesmo serviço entrega o site, a API e o WebSocket no mesmo endereço.

# Etapa 1: build do front.
FROM node:22-slim AS front
WORKDIR /front
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# Etapa 2: build do back, com o front na pasta static (os testes rodam no CI).
FROM eclipse-temurin:25-jdk AS back
RUN apt-get update && apt-get install -y --no-install-recommends unzip && rm -rf /var/lib/apt/lists/*
WORKDIR /back
COPY backend/.mvn .mvn
COPY backend/mvnw backend/pom.xml ./
RUN ./mvnw -B -q dependency:go-offline
COPY backend/src src
COPY --from=front /front/dist src/main/resources/static
RUN ./mvnw -B -q package -DskipTests

# Etapa 3: só o JRE e o .jar, com um usuário sem privilégios.
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 1001 aroeira
COPY --from=back /back/target/fila-1.0.0.jar app.jar
USER aroeira
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
