# Trabalho Individual — Testes, Docker e Observabilidade em API Spring Boot

**Aluno:** Ruan Welisson Nazario Teles  
**Matrícula:** 01799810  
**Projeto:** Jogos API (cadastro de jogos) — Spring Boot 3, Java 21, JPA, PostgreSQL

> Legenda usada no texto: **[Pesquisa]** = conceito pesquisado; **[Testado]** = executado por mim na minha máquina

---

## 1. Introdução

Uma API que "funciona na minha máquina" costuma depender de coisas invisíveis: a IDE aberta, um banco instalado à mão, senhas escritas no código e testes feitos manualmente. Este trabalho pesquisa e aplica, em uma API de jogos, os recursos que reduzem esse risco: testes automatizados, JAR executável, configuração externa, Docker, Docker Compose, logs e Actuator.

**Questão central: o que falta para a API deixar de ser só um projeto local?** Falta (1) poder verificá-la automaticamente (testes), (2) executá-la sem a IDE (JAR), (3) separar configuração de código (variáveis de ambiente), (4) empacotar o ambiente de forma reproduzível (Docker/Compose, com volume para os dados) e (5) acompanhar seu funcionamento (logs e Actuator).

## 2. Testes automatizados **[Pesquisa]**

- **Teste automatizado:** código que executa outro código e confere o resultado sem intervenção humana.
- **Manual × automatizado:** o manual é lento, repetitivo e sujeito a esquecimento; o automatizado roda em segundos a cada alteração e detecta regressões.
- **Arrange, Act, Assert:** preparar o cenário (dados e mocks), executar o método testado e verificar o resultado.
- **Cobertura:** 100% de cobertura só mostra que as linhas foram executadas, não que as asserções são boas nem que os cenários importantes foram cobertos.

## 3. JUnit e Mockito **[Pesquisa]**

- **JUnit:** descobre e executa os testes e fornece asserções (`assertEquals`, `assertThrows`).
- **Mockito:** cria objetos falsos (**mocks**) e permite programar respostas (`when(...).thenReturn(...)`) e conferir chamadas (`verify(...)`).
- **Mock:** objeto simulado que substitui uma dependência real, no meu caso o `JogoRepository`.
- **`@Mock` × `@InjectMocks`:** `@Mock` cria a dependência falsa; `@InjectMocks` cria o objeto real que está sendo testado (`JogoService`) e injeta nele os mocks.
- **`when().thenReturn()`** define o comportamento do mock; **`verify()`** confere se um método foi chamado (e quantas vezes); **`assertThrows()`** confere se a exceção esperada foi lançada.
- **Por que o teste de Service não usa PostgreSQL:** o objetivo é testar só a regra do Service. Com banco real o teste ficaria lento, dependeria de instalação e poderia falhar por motivos que não são do Service.
- **Mock sem comportamento configurado:** devolve valores padrão (`null`, `0`, `false`, `Optional.empty()`, lista vazia).
- **`assertEquals` × `verify`:** o primeiro compara resultados; o segundo confere interações com o mock.

### Teste comentado do Service (arquivo `JogoServiceTest.java`)

```java
@ExtendWith(MockitoExtension.class)   // JUnit cria os mocks, sem subir o Spring
class JogoServiceTest {

    @Mock private JogoRepository repository;      // repositório falso
    @InjectMocks private JogoService service;     // service real com o mock dentro

    @Test
    void deveCadastrarJogoValido() {
        // Arrange: cria o jogo e ensina o mock a devolver o jogo "salvo" com id
        Jogo entrada = new Jogo(null, "Chrono Trigger", "RPG", "SNES", 1995);
        Jogo salvo   = new Jogo(1L, "Chrono Trigger", "RPG", "SNES", 1995);
        when(repository.save(any(Jogo.class))).thenReturn(salvo);

        // Act: executa o método testado
        Jogo resultado = service.cadastrar(entrada);

        // Assert: confere o retorno e que o Repository foi chamado uma vez
        assertEquals(1L, resultado.getId());
        assertEquals("Chrono Trigger", resultado.getTitulo());
        verify(repository, times(1)).save(entrada);
    }
}
```

Explicação: o `when` é necessário porque o mock não sabe o que fazer com `save`; o `assertEquals` valida o resultado; o `verify` garante que o Service realmente delegou ao Repository.

**Cenários implementados (6):** sucesso: cadastrar, buscar por id existente, listar. Erro: buscar id inexistente, atualizar inexistente (com `verify(repository, never()).save(any())`) e excluir inexistente (com `verify(repository, never()).deleteById(...)`).

## 4. Testes de Service e Controller **[Pesquisa]**

- **Service:** testa regra de negócio, com Mockito, sem Spring e sem banco.
- **Controller:** testa rota, método HTTP, status, JSON e validação, usando `@WebMvcTest` e **MockMvc**, com o Service mockado (`@MockBean`).
- **MockMvc:** simula requisições HTTP ao Controller sem subir servidor real.

Testes de Controller implementados (`JogoControllerTest.java`): `POST /jogos` válido retorna 201; `GET /jogos/99` inexistente retorna 404 com mensagem; `POST` sem título retorna 400 com a mensagem de validação.

**Resultado da execução dos testes [Testado]:** _(cole aqui a saída/print de `mvn test`; o esperado é `Tests run: 9, Failures: 0, Errors: 0`)_

## 5. Build e JAR **[Pesquisa]**

- **Build:** transformar o código-fonte em um artefato executável (compilar, testar, empacotar).
- **`mvn clean package`:** `clean` apaga `target/`; em seguida o Maven compila, executa os testes e empacota o JAR.
- **JAR:** arquivo compactado com classes e recursos. No Spring Boot é um *fat JAR*, com dependências e servidor (Tomcat) embutidos, por isso roda sem IDE, só com Java.
- **Diretório `target/`:** classes compiladas, relatórios de teste e o JAR (`aplicacao.jar`, definido por `<finalName>` no `pom.xml`).
- **Executar sem IntelliJ:** `java -jar target/aplicacao.jar`.

**Evidência [Testado]:** _(print de `mvn clean package`, de `ls target` e do `java -jar` rodando)_

## 6. Configuração por ambiente **[Pesquisa]**

- **Por que não colocar segredos no código:** o repositório é compartilhado e o histórico do Git guarda tudo; uma senha commitada fica exposta mesmo se apagada depois.
- **Variáveis de ambiente:** o mesmo JAR roda em ambientes diferentes mudando só a configuração externa.
- **Profiles do Spring:** conjuntos de configuração por ambiente (`dev`, `prod`), ativados com `spring.profiles.active`.

Aplicação no projeto (`application.properties`):

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
```

Nenhuma credencial fica no código. Local: `export DB_URL=... DB_USER=... DB_PASSWORD=...`. No Compose: vêm do arquivo `.env`, que está no `.gitignore`; o repositório tem só o `.env.example`.

## 7. Docker e Docker Compose **[Pesquisa]**

- **Imagem × container:** imagem é o modelo imutável (JRE + meu JAR); container é uma instância em execução dessa imagem.
- **Parar × remover container:** parar mantém o container e seu estado; remover o apaga. Sem volume, remover o container do banco apaga os dados.
- **Docker Compose:** descreve e sobe vários containers, redes e volumes com um comando (`docker compose up`).
- **Volumes:** guardam dados fora do ciclo de vida do container.
- **`localhost` dentro do container:** é o próprio container da API, não o banco. Por isso a URL usa o nome do serviço: `jdbc:postgresql://db:5432/...`.
- **Segredos no Dockerfile:** ficam gravados nas camadas da imagem; por isso a senha entra por variável de ambiente no Compose.

### Dockerfile comentado

```dockerfile
FROM eclipse-temurin:21-jre              # imagem base só com o Java 21 (JRE), suficiente para executar
WORKDIR /app                             # pasta de trabalho dentro do container
COPY target/aplicacao.jar app.jar        # copia o JAR gerado pelo Maven para a imagem
EXPOSE 8080                              # documenta a porta da API (quem publica é o Compose)
ENTRYPOINT ["java", "-jar", "app.jar"]   # comando executado ao iniciar o container
```

### Compose comentado (`compose.yaml`)

- Serviço **`db`** (`postgres:16`): usuário, senha e nome do banco vêm do `.env`; o volume `pgdata` persiste `/var/lib/postgresql/data`; o `healthcheck` com `pg_isready` informa quando o banco está pronto.
- Serviço **`api`**: construído a partir do Dockerfile; publica a porta `8080:8080`; recebe `DB_URL`, `DB_USER` e `DB_PASSWORD` apontando para o host `db`; usa `depends_on` com `condition: service_healthy`, para só subir depois que o banco responder.

**Evidências [Testado]:** _(prints de `docker compose up --build`, `docker compose ps`, e do CRUD funcionando; teste de persistência: criar um jogo, rodar `docker compose down` e `up` de novo, sem `-v`, e conferir que o jogo continua)_

## 8. Logs e Actuator **[Pesquisa]**

- **Função dos logs:** registrar o que a aplicação faz, para diagnóstico e acompanhamento.
- **O que não logar:** senhas, tokens, chaves, dados pessoais e corpos completos de requisições sensíveis.
- No projeto, o Service registra apenas eventos e identificadores (ex.: "Jogo cadastrado com id 1", e aviso "Jogo 99 não encontrado"), nunca credenciais.
- **Actuator:** adiciona endpoints de monitoramento. Configurei só o `health` (`management.endpoints.web.exposure.include=health`) e `show-details=never`.
- **`/actuator/health`:** `{"status":"UP"}` indica que a aplicação (e componentes verificados, como a conexão com o banco) está respondendo.
- **`UP` não garante regras de negócio:** só indica que a aplicação está de pé; um bug de lógica continua possível, por isso existem os testes.
- **Cuidado com o Actuator:** endpoints como `env`, `beans` ou `heapdump` podem expor informações internas e sensíveis; por isso exponho só o necessário.

**Evidência [Testado]:** _(print de `curl http://localhost:8080/actuator/health`)_

## 9. Solução do estudo de caso (API de pedidos)

| Item | Problema que resolve | Como foi aplicado | Cuidados |
|---|---|---|---|
| Testes de Service e Controller | Ninguém sabe se uma mudança quebra algo | Mockito no Service, MockMvc no Controller | Testar também os erros; não depender de banco real |
| Geração do JAR | Dependência da IDE | `mvn clean package` + `java -jar` | Versão do Java compatível (21) |
| Variáveis de ambiente | Credenciais no `application.properties` | `${DB_URL}`, `${DB_USER}`, `${DB_PASSWORD}` | Não commitar `.env` |
| Dockerfile | "Na minha máquina funciona" | Imagem com JRE e o JAR | Sem segredos na imagem |
| Compose com PostgreSQL | Banco instalado à mão e diferente em cada máquina | Serviços `api` e `db` | Host do banco é o nome do serviço, não `localhost` |
| Volume | Perda de dados ao remover o container | `pgdata` | `docker compose down -v` apaga os dados |
| Logs | Falta de rastreio do que aconteceu | SLF4J com níveis INFO/WARN | Nunca logar segredos |
| Actuator health | Ninguém verifica a saúde | Endpoint `/actuator/health` | Expor só o necessário |

## 10. Verificação da aprendizagem

- **Dependência simulada no Service:** o Repository.
- **Teste unitário inicia a aplicação?** Não, ficaria lento e deixaria de ser unitário.
- **JAR sem IDE:** contém classes, dependências e servidor embutido; só precisa do Java.
- **Dentro do container, `localhost`:** o próprio container.
- **Banco sem volume:** os dados somem com o container.
- Demais respostas estão nas seções 2 a 8.



## 11. Referências _(abra cada link e preencha a data de acesso)_

- Spring Boot Reference Documentation — VMware/Broadcom — https://docs.spring.io/spring-boot/ — acesso em __/__/2026
- Mockito Documentation — Mockito — https://site.mockito.org/ — acesso em __/__/2026
- JUnit 5 User Guide — JUnit Team — https://junit.org/junit5/docs/current/user-guide/ — acesso em __/__/2026
- Docker Docs (Dockerfile e Compose) — Docker Inc. — https://docs.docker.com/ — acesso em __/__/2026
- PostgreSQL Official Image — Docker Hub — https://hub.docker.com/_/postgres — acesso em __/__/2026

## 12. Repositório e evidências

- Repositório: _(link)_
- Evidências: testes, JAR, containers, Actuator e persistência (prints com legenda nas seções 4 a 8).
