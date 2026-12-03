# Museu IA: API de interações

API REST em Spring Boot que registra, em banco de dados, cada interação do visitante com o jogo **IAra: memórias da inteligência**, do Museu Gamificado (eixo Inteligência Artificial) do Projeto Integrador 2026/2. Os dados ficam prontos para uso futuro em Analytics: quais eras e conteúdos são acessados, como os visitantes respondem e onde erram.

O app que consome esta API está no repositório [`museu-ia-app`](https://github.com/Caio1137/museu-ia-app).

## Tecnologias

| Item | Versão |
|---|---|
| Java | 17 ou superior |
| Spring Boot | 4.1.3 (Web MVC, Data JPA, Validation) |
| Banco padrão | H2 em arquivo (não precisa instalar nada) |
| Banco alternativo | PostgreSQL 16 (perfil `postgres`) |
| Documentação | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5, Mockito, AssertJ, MockMvc |

O Maven não precisa estar instalado: o projeto usa o Maven Wrapper (`mvnw`), que baixa a versão certa na primeira execução.

## Como executar

```bash
# Linux, macOS ou Git Bash
./mvnw spring-boot:run

# Windows (PowerShell ou CMD), dentro da pasta museu-ia-api
.\mvnw.cmd spring-boot:run
```

No PowerShell do Windows, o `.\` antes de `mvnw.cmd` é obrigatório e `&&` não funciona para encadear comandos: rode o `cd` e o comando em linhas separadas. A API fica ocupando o terminal enquanto roda, então abra **outro terminal** para o app.

A API está pronta quando aparecer `Started MuseuIaApiApplication` e sobe em `http://localhost:8080`. Depois disso:

| O quê | Endereço |
|---|---|
| Swagger UI (testar endpoints pelo navegador) | http://localhost:8080/swagger-ui.html |
| Especificação OpenAPI | http://localhost:8080/v3/api-docs |
| Console do banco H2 | http://localhost:8080/h2-console |

No console do H2, use **JDBC URL** `jdbc:h2:file:./data/museu-ia;AUTO_SERVER=TRUE`, usuário `sa` e senha em branco. Os dados ficam na pasta `data/` (ignorada pelo Git).

### Com PostgreSQL

```bash
docker compose up -d                                   # sobe um PostgreSQL 16 local
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
# no Windows: .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

Sem Docker, crie um banco `museu_ia` num PostgreSQL instalado e ajuste as variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD` (padrões em `application-postgres.properties`).

### Testes

```bash
./mvnw test          # Linux, macOS ou Git Bash
.\mvnw.cmd test      # Windows
```

São 10 testes:

| Classe | Tipo | O que verifica |
|---|---|---|
| `InteracaoServiceTest` | Unidade (Mockito) | Recusa evento de sessão inexistente sem gravar nada; grava com horário do servidor e eixo padrão |
| `ProgressoCalculadoraTest` | Unidade | Cálculo do progresso por era a partir dos eventos |
| `ApiIntegracaoTest` | Integração (MockMvc + H2 em memória) | Fluxo completo e respostas 201, 200, 400 e 404 |

Os dois testes de `InteracaoServiceTest` são os indicados para o PDF da disciplina de Teste de Software: são testes de unidade de verdade, com o repositório e o relógio substituídos por dublês.

## Endpoints

Todos recebem e devolvem JSON. Datas seguem ISO-8601 em UTC, por exemplo `2026-12-03T14:22:05.123Z`.

| Método | Rota | Para que serve | Respostas |
|---|---|---|---|
| POST | `/api/sessoes` | Abre uma sessão anônima. Aceita um `id` gerado pelo app; reenviar o mesmo id não duplica | 201 criada, 200 já existia, 400 |
| GET | `/api/sessoes/{id}` | Dados da sessão | 200, 404 |
| GET | `/api/sessoes/{id}/progresso` | Progresso por era calculado a partir dos eventos | 200, 404 |
| POST | `/api/interacoes` | Registra um evento | 201, 400, 404 se a sessão não existe |
| POST | `/api/interacoes/lote` | Registra até 100 eventos numa transação (fila offline do app) | 201, 400, 404 |
| GET | `/api/interacoes` | Lista os eventos mais recentes. Filtros opcionais: `sessaoId`, `tipo`, `periodo` (1 a 5), `limite` (1 a 500, padrão 100) | 200, 400 |
| GET | `/api/interacoes/{id}` | Um evento | 200, 404 |
| GET | `/api/analytics/resumo` | Eventos por tipo, acessos e acertos por era, taxa de acerto por desafio | 200 |

### Exemplos

Abrir sessão:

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
    "eixo": "IA",
    "conteudoId": "era2-p1",
    "desafioId": "era2-quiz",
    "resposta": "3",
    "correta": true,
    "pontuacao": 100,
    "duracaoMs": 4200,
    "ocorridoEm": "2026-12-03T14:22:05.123Z"
  }'
```

### Formato de erro

Todo erro volta no mesmo formato, em português:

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

Validações aplicadas: campos obrigatórios (`sessaoId`, `tipoEvento`, `tela`, `ocorridoEm`), `periodo` entre 1 e 5, tamanhos máximos de texto, pontuação e duração não negativas, `ERA_ACESSADA` exige período e `RESPOSTA_ENVIADA` exige `correta`.

## Modelo de dados

Duas tabelas, criadas automaticamente pelo Hibernate.

### `sessao`

Uma visita anônima. Não há nome, e-mail nem dado pessoal (LGPD).

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | UUID, PK | Gerado pelo app ou pela API |
| `iniciada_em` | timestamp | Quando a API registrou a sessão |
| `plataforma` | varchar(20) | `web`, `android` ou `ios` |
| `versao_app` | varchar(20) | Versão do app |

### `interacao`

Uma ação do visitante. Índices em `sessao_id` e em `(tipo_evento, periodo)`.

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | bigint, PK | Sequencial |
| `sessao_id` | UUID, FK | Sessão do visitante |
| `tipo_evento` | varchar(30) | Ver tabela abaixo |
| `tela` | varchar(80) | Tela ou fase, como `ERA_2_QUIZ` ou `FINAL_ORDENACAO` |
| `periodo` | int, nulo | Era de 1 a 5; nulo fora das eras |
| `eixo` | varchar(20) | `IA`, `HARDWARE`, `SOFTWARE` ou `SEGURANCA`; padrão `IA` |
| `conteudo_id` | varchar(100), nulo | Ficha aberta ou pergunta respondida |
| `desafio_id` | varchar(100), nulo | Desafio em andamento |
| `resposta` | varchar(2000), nulo | Alternativa escolhida ou ordem montada |
| `correta` | boolean, nulo | Se a resposta estava certa |
| `pontuacao` | int, nulo | Pontos obtidos |
| `duracao_ms` | bigint, nulo | Tempo até responder |
| `ocorrido_em` | timestamp | Data e hora no aparelho |
| `recebido_em` | timestamp | Data e hora em que a API recebeu |

### Tipos de evento

| Tipo | Quando o app envia |
|---|---|
| `SESSAO_INICIADA` | Primeira abertura do jogo ou ao recomeçar |
| `TELA_VISITADA` | Tutorial, fontes ou painel |
| `ERA_ACESSADA` | Entrada na sala de uma era |
| `FICHA_ABERTA` | Abertura de uma ficha de conteúdo |
| `DESAFIO_INICIADO` | Início de um checkpoint ou do desafio final |
| `RESPOSTA_ENVIADA` | Cada resposta confirmada |
| `DICA_USADA` | Pedido de dica |
| `DESAFIO_CONCLUIDO` | Fim de um checkpoint ou do desafio final |
| `JOGO_CONCLUIDO` | Fim do jogo |

### Consultas úteis para Analytics

```sql
-- Volume de eventos por tipo
SELECT tipo_evento, COUNT(*) FROM interacao GROUP BY tipo_evento ORDER BY 2 DESC;

-- Perguntas que mais derrubam os visitantes
SELECT conteudo_id,
       COUNT(*) AS respostas,
       SUM(CASE WHEN correta THEN 1 ELSE 0 END) AS acertos,
       AVG(duracao_ms) / 1000.0 AS segundos_em_media
FROM interacao
WHERE tipo_evento = 'RESPOSTA_ENVIADA'
GROUP BY conteudo_id
ORDER BY SUM(CASE WHEN correta THEN 1 ELSE 0 END) * 1.0 / COUNT(*);

-- Funil: quantas sessões chegaram a cada era
SELECT periodo, COUNT(DISTINCT sessao_id) AS sessoes
FROM interacao
WHERE tipo_evento = 'ERA_ACESSADA'
GROUP BY periodo
ORDER BY periodo;

-- Fichas mais lidas
SELECT conteudo_id, COUNT(*) FROM interacao WHERE tipo_evento = 'FICHA_ABERTA' GROUP BY conteudo_id ORDER BY 2 DESC;
```

## Estrutura do código

```
src/main/java/br/com/museuia/api/
  config/       AppConfig: relógio injetável, CORS para o app web, dados do Swagger
  controller/   SessaoController, InteracaoController, AnalyticsController
  dto/          Records de entrada e saída, com Bean Validation
  exception/    RecursoNaoEncontradoException e GlobalExceptionHandler
  model/        Entidades Sessao e Interacao, enums TipoEvento e Eixo
  repository/   Spring Data JPA, com consultas agregadas por projeção
  service/      Regras de negócio e ProgressoCalculadora (função pura)
```

Camadas: Controller recebe e valida, Service aplica as regras, Repository acessa o banco. As entidades não têm setters; DTOs são `record`s imutáveis.

## Decisões técnicas

| Decisão | Motivo |
|---|---|
| H2 em arquivo como padrão | Roda em qualquer máquina do grupo e da banca sem instalar banco; PostgreSQL fica a um perfil de distância |
| Id da sessão pode vir do app | O app funciona offline e guarda eventos antes de falar com a API |
| Endpoint de lote | O app envia a fila acumulada numa só transação |
| `ocorridoEm` e `recebidoEm` separados | Distingue quando a ação aconteceu de quando chegou, útil com envio atrasado |
| Relógio (`Clock`) injetado | Testes com horário fixo e resultado previsível |
| Sessão anônima | LGPD: o público inclui adolescentes (art. 14) |
