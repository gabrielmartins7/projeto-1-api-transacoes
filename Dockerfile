# ---------- Estágio 1: compila ----------
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

# Primeiro só o pom: baixa as dependências e guarda em cache.
# Se depois só o código mudar, este passo não roda de novo.
COPY pom.xml .
RUN mvn -q dependency:go-offline

# Agora o código, e gera o .jar (os testes rodam na esteira do passo 7)
COPY src ./src
RUN mvn -q package -DskipTests

# ---------- Estágio 2: roda ----------
FROM eclipse-temurin:25-jre
WORKDIR /app

# Usuário sem poder de administrador
RUN useradd --system --uid 1001 app
USER app

# Do estágio 1, só o .jar
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]