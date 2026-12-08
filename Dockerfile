# Imagem base só com o Java (JRE) 21: suficiente para EXECUTAR o JAR
FROM eclipse-temurin:21-jre

# Pasta de trabalho dentro do container
WORKDIR /app

# Copia o JAR gerado por "mvn clean package" para dentro da imagem
COPY target/aplicacao.jar app.jar

# Documenta a porta da API (não publica sozinha; quem publica é o compose)
EXPOSE 8080

# Comando executado quando o container inicia
ENTRYPOINT ["java", "-jar", "app.jar"]
