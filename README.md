# Jogos API

API REST (Spring Boot 3, Java 21, JPA, PostgreSQL) para cadastro de jogos.

## Endpoints
| Método | Rota | Descrição |
|---|---|---|
| POST | /jogos | cadastra |
| GET | /jogos | lista |
| GET | /jogos/{id} | busca por id (404 se não existir) |
| PUT | /jogos/{id} | atualiza |
| DELETE | /jogos/{id} | exclui |
| GET | /actuator/health | saúde da aplicação |

Exemplo de corpo: `{"titulo":"Chrono Trigger","genero":"RPG","plataforma":"SNES","anoLancamento":1995}`

## Requisitos
Java 21, Maven, Docker e Docker Compose.

## Rodar os testes (6 de Service com Mockito + 3 de Controller com MockMvc)
    mvn test

## Gerar e executar o JAR (fora da IDE)
Precisa de um PostgreSQL acessível. Defina as variáveis e rode:

    mvn clean package
    export DB_URL=jdbc:postgresql://localhost:5432/jogosdb
    export DB_USER=jogos
    export DB_PASSWORD=sua_senha
    java -jar target/aplicacao.jar

(No PowerShell: `$env:DB_URL="..."`.)

## Rodar com Docker Compose
    cp .env.example .env      # edite a senha
    mvn clean package
    docker compose up --build
    curl http://localhost:8080/actuator/health

Parar mantendo os dados: `docker compose down`
Apagar também o volume: `docker compose down -v`



# Evidências de execução:

## Testes:
![01-testes.png](evidencias/01-testes.png)

## Containers:
![containers.png](evidencias/containers.png)

## Crud:
![CRUD.png](evidencias/CRUD.png)

## Jar executando:
![jar-executando.png](evidencias/jar-executando.png)
