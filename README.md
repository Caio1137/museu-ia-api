# museu-ia-api

API REST em Spring Boot que grava no banco cada interação do jogador com o jogo **IAra: Memórias da Inteligência** (Museu Gamificado, eixo Inteligência Artificial, Projeto Integrador 2026/2). Os dados ficam prontos para Analytics: que eras e conteúdos são acessados, como os jogadores respondem e onde erram.

O app que usa esta API é o [museu-ia-app](https://github.com/Caio1137/museu-ia-app).

Grupo: Caio Caetano Marques, Ruben Borges de Souza e Pedro Lucas.

## Tecnologias

- Java 17 ou mais novo
- Spring Boot 4.1 (Web MVC, Data JPA, Validation)
- PostgreSQL 16 ou mais novo (H2 nos testes e no perfil `h2`)
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, AssertJ e MockMvc

Não precisa instalar o Maven, o projeto usa o Maven Wrapper (`mvnw`).

## Como executar

### 1. Criar o banco (só na primeira vez)

A API usa o banco `museu_ia` com usuário `museu` e senha `museu`. As tabelas são criadas sozinhas quando a API sobe.

Com o PostgreSQL instalado, rode o comando abaixo. Ele pede a senha do usuário `postgres`, a que foi definida na instalação.

```powershell
# Windows (troque o 18 pela versão instalada)
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -U postgres -c "CREATE ROLE museu LOGIN PASSWORD 'museu';" -c "CREATE DATABASE museu_ia OWNER museu;"
```

```bash
# Linux ou macOS
psql -h localhost -U postgres -c "CREATE ROLE museu LOGIN PASSWORD 'museu';" -c "CREATE DATABASE museu_ia OWNER museu;"
```

Também dá para criar pelo pgAdmin, ou subir um PostgreSQL já pronto com Docker: `docker compose up -d`.

Para usar outro servidor, usuário ou senha, defina as variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD`.

### 2. Subir a API

```bash
./mvnw spring-boot:run        # Linux, macOS ou Git Bash
.\mvnw.cmd spring-boot:run    # Windows
```

A API está pronta quando aparece `Started MuseuIaApiApplication`. Ela roda em http://localhost:8080 e o Swagger fica em http://localhost:8080/swagger-ui.html.

No PowerShell o `.\` é obrigatório e o `&&` não funciona: rode o `cd` e o comando em linhas separadas. Deixe esse terminal aberto e use outro para o app.

### Ver os dados

No pgAdmin: Servers → PostgreSQL → Databases → `museu_ia` → Query Tool.

```sql
SELECT * FROM interacao ORDER BY id DESC;
```

Pelo terminal: `psql -h localhost -U museu -d museu_ia` (senha `museu`).

### Sem PostgreSQL

Dá para rodar com o H2, que não precisa instalar nada (os dados ficam na pasta `data/`):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"   # Windows
```

O console do H2 fica em http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/museu-ia;AUTO_SERVER=TRUE`, usuário `sa`, sem senha).

### Testes

```bash
./mvnw test        # ou .\mvnw.cmd test no Windows
```

São 10 testes e não precisam do PostgreSQL (usam H2 em memória):

- `ProgressoCalculadoraTest` (unidade): cálculo do progresso por era
- `InteracaoServiceTest` (unidade, com Mockito): sessão inexistente não grava nada; evento gravado com horário do servidor e eixo padrão
- `ApiIntegracaoTest` (integração, MockMvc): fluxo completo e respostas 201, 200, 400 e 404

## Endpoints

Todos recebem e devolvem JSON. As datas são ISO-8601 em UTC, por exemplo `2026-12-03T14:22:05.123Z`.

| Método | Rota | O que faz | Respostas |
|---|---|---|---|
| POST | `/api/sessoes` | Abre uma sessão anônima. Aceita um `id` gerado pelo app; mandar o mesmo id de novo não duplica | 201, 200 se já existia, 400 |
| GET | `/api/sessoes/{id}` | Dados da sessão | 200, 404 |
| GET | `/api/sessoes/{id}/progresso` | Progresso por era, calculado pelos eventos | 200, 404 |
| POST | `/api/interacoes` | Registra um evento | 201, 400, 404 se a sessão não existe |
| POST | `/api/interacoes/lote` | Registra até 100 eventos numa transação (fila offline do app) | 201, 400, 404 |
| GET | `/api/interacoes` | Eventos mais recentes. Filtros opcionais: `sessaoId`, `tipo`, `periodo` (1 a 5), `limite` (1 a 500, padrão 100) | 200, 400 |
| GET | `/api/interacoes/{id}` | Um evento | 200, 404 |
| GET | `/api/analytics/resumo` | Eventos por tipo, acessos e acertos por era e taxa de acerto por desafio | 200 |

Abrir uma sessão:

```bash
curl -X POST http://localhost:8080/api/sessoes \
  -H "Content-Type: application/json" \
  -d '{"id":"3d6f0a1e-1111-4222-8333-444455556666","plataforma":"web","versaoApp":"0.1.0"}'
```

Registrar uma resposta:

```bash
curl -X POST http://localhost:8080/api/interacoes \
  -H "Content-Type: application/json" \
  -d '{
    "sessaoId": "3d6f0a1e-1111-4222-8333-444455556666",
    "tipoEvento": "RESPOSTA_ENVIADA",
    "tela": "ERA_2_QUIZ",
    "periodo": 2,
    "conteudoId": "era2-p1",
    "desafioId": "era2-quiz",
    "resposta": "3",
    "correta": true,
    "pontuacao": 100,
    "duracaoMs": 4200,
    "ocorridoEm": "2026-12-03T14:22:05.123Z"
  }'
```

Os erros sempre voltam no mesmo formato:

```json
{
  "timestamp": "2026-12-03T14:22:06Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos na requisição",
  "caminho": "/api/interacoes",
  "campos": [{ "campo": "periodo", "mensagem": "deve estar entre 1 e 5" }]
}
```

Validações: `sessaoId`, `tipoEvento`, `tela` e `ocorridoEm` são obrigatórios; `periodo` vai de 1 a 5; textos têm tamanho máximo; pontuação e duração não podem ser negativas; `ERA_ACESSADA` precisa do período e `RESPOSTA_ENVIADA` precisa do campo `correta`.

## Modelo de dados

Duas tabelas, criadas pelo Hibernate.

### `sessao`

Uma visita anônima, sem nome, e-mail ou qualquer dado pessoal (LGPD).

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | UUID, PK | Gerado pelo app ou pela API |
| `iniciada_em` | timestamp | Quando a API registrou a sessão |
| `plataforma` | varchar(20) | `web`, `android` ou `ios` |
| `versao_app` | varchar(20) | Versão do app |

### `interacao`

Uma ação do jogador. Tem índices em `sessao_id` e em `(tipo_evento, periodo)`.

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | bigint, PK | Sequencial |
| `sessao_id` | UUID, FK | Sessão do jogador |
| `tipo_evento` | varchar(30) | Ver a tabela abaixo |
| `tela` | varchar(80) | Tela ou fase, como `ERA_2_QUIZ` |
| `periodo` | int, nulo | Era de 1 a 5; nulo fora das eras |
| `eixo` | varchar(20) | `IA`, `HARDWARE`, `SOFTWARE` ou `SEGURANCA` (padrão `IA`) |
| `conteudo_id` | varchar(100), nulo | Ficha aberta ou pergunta respondida |
| `desafio_id` | varchar(100), nulo | Desafio em andamento |
| `resposta` | varchar(2000), nulo | Alternativa escolhida ou ordem montada |
| `correta` | boolean, nulo | Se a resposta estava certa |
| `pontuacao` | int, nulo | Pontos ganhos |
| `duracao_ms` | bigint, nulo | Tempo até responder |
| `ocorrido_em` | timestamp | Data e hora no aparelho |
| `recebido_em` | timestamp | Data e hora em que a API recebeu |

`ocorrido_em` e `recebido_em` são separados porque o app pode mandar eventos atrasados (quando estava sem internet).

### Tipos de evento

| Tipo | Quando o app envia |
|---|---|
| `SESSAO_INICIADA` | Primeira abertura do jogo ou novo jogo |
| `TELA_VISITADA` | Telas de apoio (história, arquivo, créditos, painel) |
| `ERA_ACESSADA` | Entrada na sala de uma era |
| `FICHA_ABERTA` | Abertura de uma ficha de conteúdo |
| `DESAFIO_INICIADO` | Início de um duelo ou do desafio final |
| `RESPOSTA_ENVIADA` | Cada resposta |
| `DICA_USADA` | Pedido de dica |
| `DESAFIO_CONCLUIDO` | Fim de um duelo ou do desafio final |
| `JOGO_CONCLUIDO` | Fim do jogo |

### Consultas para Analytics

```sql
-- eventos por tipo
SELECT tipo_evento, COUNT(*) FROM interacao GROUP BY tipo_evento ORDER BY 2 DESC;

-- perguntas com menos acertos
SELECT conteudo_id,
       COUNT(*) AS respostas,
       SUM(CASE WHEN correta THEN 1 ELSE 0 END) AS acertos,
       AVG(duracao_ms) / 1000.0 AS segundos_em_media
FROM interacao
WHERE tipo_evento = 'RESPOSTA_ENVIADA'
GROUP BY conteudo_id
ORDER BY SUM(CASE WHEN correta THEN 1 ELSE 0 END) * 1.0 / COUNT(*);

-- quantas sessões chegaram a cada era
SELECT periodo, COUNT(DISTINCT sessao_id) AS sessoes
FROM interacao
WHERE tipo_evento = 'ERA_ACESSADA'
GROUP BY periodo
ORDER BY periodo;

-- fichas mais abertas
SELECT conteudo_id, COUNT(*) FROM interacao WHERE tipo_evento = 'FICHA_ABERTA' GROUP BY conteudo_id ORDER BY 2 DESC;
```

## Estrutura

```
src/main/java/br/com/museuia/api/
  config/       relógio, CORS e Swagger
  controller/   SessaoController, InteracaoController, AnalyticsController
  dto/          records de entrada e saída, com Bean Validation
  exception/    RecursoNaoEncontradoException e GlobalExceptionHandler
  model/        entidades Sessao e Interacao, enums TipoEvento e Eixo
  repository/   Spring Data JPA
  service/      regras de negócio e ProgressoCalculadora
```

Camadas: o Controller recebe e valida, o Service aplica as regras e o Repository acessa o banco. As entidades não têm setters e os DTOs são records.

## Decisões técnicas

- **PostgreSQL** como banco principal, por ser o que se usa em produção e aguentar bem as consultas de Analytics. O H2 fica para os testes e para rodar numa máquina sem PostgreSQL.
- **Id da sessão pode vir do app**: o jogo funciona offline e guarda os eventos antes de falar com a API.
- **Endpoint de lote**: o app manda a fila acumulada de uma vez, numa transação só.
- **`ocorridoEm` e `recebidoEm` separados**: diferencia quando a ação aconteceu de quando chegou.
- **Relógio (`Clock`) injetado**: os testes usam um horário fixo e o resultado é sempre o mesmo.
- **Sessão anônima**: o público inclui adolescentes, então nenhum dado pessoal é guardado (LGPD, art. 14).
- **Erros no mesmo formato e em português**: o app sabe sempre qual campo corrigir.
