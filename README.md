# API de Monitoramento de Máquinas Industriais

API REST em **Java 21 + Spring Boot** para o monitoramento das máquinas industriais da
**CloudTech Solutions**. Permite cadastrar máquinas, registrar os dados de produção e consumo de
energia e consultar o histórico, tudo por requisições HTTP.

Situação de Aprendizagem de **Backend, DevOps e Computação em Nuvem** — SENAI, 2º semestre de ADS.

| | Endereço |
|---|---|
| Produção (Railway) | `COLAR-URL-RAILWAY` |
| Desenvolvimento | <http://localhost:8081> |

---

## Sumário

1. [Stack](#stack)
2. [Requisitos atendidos](#requisitos-atendidos)
3. [Endpoints](#endpoints)
4. [Estrutura do projeto](#estrutura-do-projeto)
5. [Como executar](#como-executar)
6. [Testes automatizados](#testes-automatizados)
7. [Testes manuais com Thunder Client](#testes-manuais-com-thunder-client)
8. [Integração Contínua](#integração-contínua)
9. [Deploy na Railway](#deploy-na-railway)
10. [Decisões de implementação](#decisões-de-implementação)

---

## Stack

| Tecnologia | Versão | Para que serve |
|---|---|---|
| Java | 21 | Linguagem |
| Spring Boot | 4.1.2 | Base da aplicação, com Tomcat embutido |
| Spring Web MVC | via Boot | Controllers REST e conversão automática para JSON |
| JUnit 5 | via Boot | Execução dos testes automatizados |
| MockMvc | via Boot | Simula requisições HTTP sem subir um servidor real |
| Maven (wrapper) | 3.9 | Build e empacotamento, sem precisar instalar o Maven |
| Docker | — | Imagem multi-stage usada no deploy |
| GitHub Actions | — | Pipeline de Integração Contínua |
| Railway | — | Hospedagem da aplicação na nuvem |

## Requisitos atendidos

| Requisito | Onde |
|---|---|
| **RF01** — Cadastrar máquina (identificação, tipo, setor, status) | `POST /maquinas/cadastro` |
| **RF02** — Registrar dados de produção (consumo kW, horário, peças) | `POST /producao` |
| **RF03** — Consultar máquinas cadastradas | `GET /maquinas` |
| **RF04** — Consultar dados de produção e consumo | `GET /producao` |
| **RF05** — Verificar status da aplicação | `GET /status` |
| Histórico de produção e consumo por máquina | `GET /producao?maquinaId=1` |

## Endpoints

### Aplicação

| Método | Rota | Resposta | Descrição |
|---|---|---|---|
| `GET` | `/` | 200 | Página inicial, com a lista de endpoints |
| `GET` | `/status` | 200 | Diagnóstico: `{"status":"online", ...}` |
| `GET` | `/versao` | 200 | Versão publicada da aplicação |

### Máquinas

| Método | Rota | Resposta | Descrição |
|---|---|---|---|
| `GET` | `/maquinas` | 200 | Lista todas as máquinas |
| `GET` | `/maquinas/{id}` | 200 / 404 | Uma máquina específica |
| `POST` | `/maquinas/cadastro` | **201** | Cadastra uma máquina |
| `PUT` | `/maquinas/{id}` | 200 / 404 | Atualiza os dados de uma máquina |
| `DELETE` | `/maquinas/{id}` | **204** / 404 | Remove uma máquina |

**Corpo do POST e do PUT** (o `id` é gerado pela API e pode ser omitido):

```json
{
  "nome": "Maquina CNC 01",
  "tipo": "CNC",
  "setor": "Usinagem",
  "status": "em operacao"
}
```

### Produção

| Método | Rota | Resposta | Descrição |
|---|---|---|---|
| `GET` | `/producao` | 200 | Lista todos os registros |
| `GET` | `/producao?maquinaId=1` | 200 | Histórico de uma máquina |
| `GET` | `/producao/{id}` | 200 / 404 | Um registro específico |
| `POST` | `/producao` | **201** | Registra consumo, horário e peças |
| `PUT` | `/producao/{id}` | 200 / 404 | Corrige um registro |
| `DELETE` | `/producao/{id}` | **204** / 404 | Remove um registro |

**Corpo do POST e do PUT:**

```json
{
  "maquinaId": 1,
  "consumoKw": 12.5,
  "horarioAcionamento": "08:30",
  "pecasProduzidas": 150
}
```

### Códigos HTTP usados

| Código | Quando |
|---|---|
| `200 OK` | Consulta ou alteração bem-sucedida |
| `201 Created` | Cadastro bem-sucedido — o recurso passou a existir |
| `204 No Content` | Exclusão bem-sucedida — não há corpo a devolver |
| `404 Not Found` | O `id` informado não existe |

## Estrutura do projeto

```
monitoramento-maquinas/
├── src/
│   ├── main/java/com/senai/monitoramento/
│   │   ├── MonitoramentoApplication.java   # ponto de entrada
│   │   ├── models/                         # Maquina, RegistroProducao
│   │   └── controller/                     # Aplicacao, Maquina, Producao
│   ├── main/resources/application.properties
│   └── test/java/com/senai/monitoramento/  # testes JUnit 5 + MockMvc
├── .github/workflows/pipeline.yml          # pipeline de CI
├── Dockerfile                              # imagem usada no deploy
├── .dockerignore
├── .gitignore
├── pom.xml
└── README.md
```

> O enunciado sugere uma pasta `tests/` na raiz. Em um projeto Maven o lugar dos testes é
> `src/test/java`, que é onde o `mvn test` os procura — é a mesma coisa, no layout padrão da
> ferramenta.

## Como executar

**Pré-requisito:** Java 21 (o Maven vem junto, pelo wrapper).

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A aplicação sobe em <http://localhost:8081>. Confira com:

```bash
curl http://localhost:8081/status
# {"status":"online","mensagem":"Aplicacao de monitoramento em execucao"}
```

### Empacotar

```bash
.\mvnw.cmd clean package
java -jar target/monitoramento-maquinas-0.0.1-SNAPSHOT.jar
```

### Rodar com Docker

```bash
docker build -t monitoramento-maquinas .
docker run -p 8081:8081 monitoramento-maquinas
```

## Testes automatizados

```bash
.\mvnw.cmd test
```

São **17 testes** em quatro classes, escritos com **JUnit 5 + MockMvc**:

| Classe | Cobre |
|---|---|
| `MonitoramentoApplicationTests` | A aplicação inicia sem erro de configuração |
| `AplicacaoControllerTest` | `GET /`, `GET /status` e `GET /versao` respondem 200 com o conteúdo certo |
| `MaquinaControllerTest` | Listar, cadastrar (201), consultar por id, id inexistente (404), alterar e excluir (204) |
| `ProducaoControllerTest` | Listar, filtrar por máquina, registrar (201), id inexistente (404), corrigir e excluir |

O `MockMvc` simula a requisição HTTP e verifica **o código de status e o JSON da resposta** sem
subir um servidor Tomcat de verdade — por isso a suíte roda em segundos e cabe no pipeline a cada
push.

Os testes **não dependem da ordem de execução**: os dados ficam em memória e o JUnit não garante
a ordem dos métodos, então cada teste que altera ou exclui algo cadastra o seu próprio registro
antes, em vez de mexer na carga inicial.

## Testes manuais com Thunder Client

Extensão do VS Code. Em requisições com corpo, use a aba **Body → JSON** e o header
`Content-Type: application/json`.

| # | Método | URL | Esperado |
|---|---|---|---|
| 1 | `GET` | `/` | 200, apresentação da API |
| 2 | `GET` | `/status` | 200, `"status": "online"` |
| 3 | `GET` | `/maquinas` | 200, as 3 máquinas da carga inicial |
| 4 | `POST` | `/maquinas/cadastro` | **201**, a máquina com o `id` gerado |
| 5 | `GET` | `/maquinas/4` | 200, a máquina recém-cadastrada |
| 6 | `PUT` | `/maquinas/4` | 200, os dados atualizados |
| 7 | `DELETE` | `/maquinas/4` | **204**, sem corpo |
| 8 | `GET` | `/maquinas/4` | **404**, depois de excluída |
| 9 | `GET` | `/producao` | 200, os 3 registros iniciais |
| 10 | `POST` | `/producao` | **201**, o registro com `id` |
| 11 | `GET` | `/producao?maquinaId=1` | 200, só o histórico da máquina 1 |

> **Na aplicação publicada, use sempre `https://`.** Chamar por `http://` pode fazer o POST se
> comportar como GET, sem criar nada.

## Integração Contínua

`.github/workflows/pipeline.yml` roda automaticamente em cada `push` e `pull request` para `main`
e `develop`:

```mermaid
flowchart LR
    A["push / pull request"] --> B["Baixar o codigo<br/>actions/checkout"]
    B --> C["Configurar Java 21<br/>actions/setup-java"]
    C --> D["mvn clean package<br/>dependencias + compilacao + testes"]
    D -->|"algum teste falhou"| E["Workflow vermelho<br/>sem artefato"]
    D -->|"tudo passou"| F["Publicar o JAR<br/>upload-artifact"]
```

Os três passos centrais acontecem em um comando só: `mvn clean package` baixa as dependências,
compila e **executa os testes antes de empacotar**. Teste falhando significa build falhando — o
erro aparece no push, não na apresentação.

O `.jar` gerado fica disponível para download na própria página da execução do workflow.

## Deploy na Railway

1. Suba o repositório no GitHub.
2. Em <https://railway.com>, **New Project → Deploy from GitHub repo** e selecione o repositório.
3. A Railway detecta o `Dockerfile` e constrói a imagem. Nos *Build Logs* deve aparecer
   `Using detected Dockerfile!`.
4. **Settings → Networking → Generate Domain** gera a URL pública.
5. Se o build falhar por não achar o `pom.xml`, aponte **Settings → Source → Root Directory**
   para a pasta do projeto.

Nada precisa ser configurado além disso: a aplicação lê a porta de `server.port=${PORT:8081}`, e
`PORT` é injetada pela Railway. **É o ajuste que faz o deploy funcionar** — com a porta fixa, a
aplicação sobe em uma porta diferente da publicada e o domínio gerado não responde.

Depois de publicar, repita os testes do Thunder Client contra a URL da Railway.

## Decisões de implementação

| Decisão | Por quê |
|---|---|
| **Dados em memória**, sem banco | O enunciado não pede persistência. A consequência precisa ser dita: reiniciar a aplicação (ou publicar um novo deploy) devolve os dados ao estado inicial |
| **Carga inicial** de 3 máquinas e 3 registros | O `GET` já responde com conteúdo na primeira chamada, em vez de uma lista vazia nos prints de evidência |
| **`CopyOnWriteArrayList` e `AtomicLong`** | Um servidor web atende várias requisições em paralelo. Com `ArrayList` e um `long` comum, dois cadastros simultâneos poderiam receber o mesmo id |
| **O `id` é sempre gerado pela API** | Ignorar o `id` que venha no corpo impede que dois cadastros disputem o mesmo número |
| **404 em vez de 200 com corpo vazio** | Quem consome a API precisa distinguir "não encontrei" de "encontrei e está vazio" |
| **201 no cadastro, 204 na exclusão** | Códigos corretos para cada operação, como o enunciado pede |
| **`RegistroProducao` tem `id` próprio** | Uma máquina produz vários registros; sem id próprio não haveria como alterar ou excluir um registro específico |
| **Uma única classe com `@SpringBootApplication`** | A anotação marca a raiz da aplicação. Repeti-la em um model transformaria o model em uma segunda configuração da aplicação |
