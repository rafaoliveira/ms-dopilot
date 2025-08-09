FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copiar o pom.xml e baixar as dependências
COPY pom.xml .
RUN mvn dependency:go-offline

# Copiar o código fonte e realizar o build
COPY src/ ./src/
RUN mvn clean package -DskipTests

# Estágio de execução
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copiar o jar gerado do estágio anterior
COPY --from=build /app/target/*.jar app.jar

# Porta que a aplicação irá utilizar
EXPOSE 8080

# Comando para executar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
