# Case NovaShop — Peers Group

Análise exploratória da base **NovaShop** (pedidos, clientes, produtos, itens, avaliações e tickets) para o case da Peers: **API em Java (Spring Boot)** com padrão **Facade** e **SOLID**, e **dashboard em React (Vite + Recharts)** com as perguntas orientadoras e **painel extra** (avaliações, suporte, canal de venda, reconciliação de valores).

| Camada | Tecnologia |
|--------|------------|
| Backend | Java 17, Spring Boot 3, Maven, SpringDoc OpenAPI (Swagger UI), Apache Commons Math (Welch) |
| Frontend | React 19, TypeScript, Vite 5, Recharts |
| Dados | CSV na raiz do repositório (configurável) |

## Estrutura do repositório

```text
Teste-Peers/
├── backend/                    # API REST (Spring Boot)
├── frontend/                   # Dashboard (Vite + React)
├── docs/
│   └── diagrams/               # PNG (opcional)
├── pedidos.csv
├── clientes.csv
├── itens_pedido.csv
├── produtos.csv
├── tickets_suporte.csv         # obrigatório para a API (suporte)
└── avaliacoes.csv              # obrigatório para a API (notas)
```

## Pré-requisitos

- **Java 17+** e **Maven** (backend)
- **Node.js 20+** e **npm** (frontend)

Ou use **Docker** (abaixo) para subir API + dashboard sem instalar Java/Node na máquina.

## Como executar

Suba o **backend antes** do frontend (o proxy do Vite encaminha `/api` para a porta 8080).

### Backend

Os CSV devem ficar na pasta configurada em `backend/src/main/resources/application.properties` (`novashop.csv-base-path`, padrão `..` = raiz do repo ao rodar a partir de `backend/`).

```bash
cd backend
mvn spring-boot:run
```

- **Endpoint:** `GET http://localhost:8080/api/analysis/report`  
- **Resposta:** JSON com, entre outros, `pedidosPorStatus`, `top10Produtos`, `ticketMedioPorSegmento`, `volumeMensal2023e2024`, `metricasPorCanalAquisicao`, `qualidadeDados`, `insightsAvaliacoes`, `insightsTicketsSuporte`, `metricasPorCanalVenda`, `reconciliacaoValorPedidos`.

Na subida, o backend exige os arquivos **`avaliacoes.csv`** e **`tickets_suporte.csv`** no mesmo diretório dos demais CSV (veja `novashop.csv-base-path`).

**OpenAPI (Swagger UI):** com o backend no ar, abra **http://localhost:8080/swagger-ui.html** para explorar o contrato e testar o endpoint. O JSON bruto do schema fica em **http://localhost:8080/v3/api-docs**.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Abra o URL indicado no terminal (em geral **http://localhost:5173**). O proxy está em `frontend/vite.config.ts`.

### API + frontend juntos (opcional)

Na **raiz do repositório**, após `npm install` (instala o `concurrently`):

```bash
npm install
npm run dev
```

Isso sobe o Spring Boot e o Vite em paralelo (requer Maven e Node no `PATH`).

### Build de produção (somente frontend)

```bash
cd frontend
npm run build
```

Saída em `frontend/dist/` (servir com Nginx, S3, etc., apontando chamadas de API para o host da API).

## Docker Compose (API + frontend + CSV)

Na **raiz do repositório** (onde estão os `.csv`):

```bash
docker compose up --build
```

- **Dashboard (Nginx → proxy `/api`):** [http://localhost:8082](http://localhost:8082)  
- **API direta:** [http://localhost:8080](http://localhost:8080)  
- **Health (Actuator):** [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) — o serviço `web` só sobe depois do `api` ficar **healthy** (`depends_on` com `condition: service_healthy`).

O compose monta a raiz do repo em **`/data`** (somente leitura) dentro do container da API; `NOVASHOP_CSV_BASE_PATH=/data` aponta para os seis CSV esperados.

Requisitos: **Docker** e **Docker Compose**; os arquivos `*.csv` devem existir na raiz antes de subir.

## Diagramas

Imagens geradas para documentação (GitHub / apresentações):

| Preview | Arquivo |
|---------|---------|
| Pacotes | [diagrama de pacotes.png](docs/diagrams/diagrama%20de%20pacotes.png) |
| Sequência | [diagrama de sequencia.png](docs/diagrams/diagrama%20de%20sequencia.png) |
| Caso de uso | [Diagrama caso de uso.png](docs/diagrams/Diagrama%20caso%20de%20uso.png) |
| Requisitos | [diagrama de requisitos.png](docs/diagrams/diagrama%20de%20requisitos.png) |
| Implantação | [Diagrama de implantacao.png](docs/diagrams/Diagrama%20de%20implantacao.png) |

## Arquitetura (resumo)

- **Facade:** `NovaShopAnalysisFacade` expõe `gerarRelatorioCompleto()` e compõe os analisadores.
- **SOLID:** contratos em `analysis.contract`, implementações em `analysis.impl`; dados via `INovaShopDatasetSource`; CSV via `CsvNovaShopDatasetLoader` (leitura dos arquivos **em paralelo** na carga inicial; dataset em memória para o escopo do case).
- **Frontend:** consome só a API; gráficos com **Recharts**.

## Perguntas do case (cobertura na UI)

1. Volume de pedidos por status (tabela + barras + pizza).
2. Top 10 produtos por quantidade e receita alocada.
3. Ticket médio B2C vs B2B e teste t de Welch (α = 5%).
4. Evolução mensal 2023–2024 e texto com hipóteses para picos e quedas.
5. Canal de aquisição: taxa de cancelamento e valor médio (clientes → pedidos).
6. Qualidade dos dados: tratamentos, nulos e alertas documentados pelo backend.

**Seção 7 (extra):** distribuição de notas e tickets de suporte; cancelamento e ticket por **canal de venda** do pedido; reconciliação `valor_total` × soma dos pesos das linhas de item.

## Erros na API (JSON)

Com `spring.mvc.problemdetails.enabled=true`, respostas de erro seguem **RFC 9457** (`application/problem+json`): título, detalhe, `instance`, etc. O `GlobalExceptionHandler` trata 404, `ResponseStatusException`, validação de negócio (`IllegalArgumentException` / `IllegalStateException`, por exemplo CSV ausente ou formato inválido) e fallback 500.

## Solução de problemas

- **Erro ao carregar dados no dashboard:** confira se o Spring está em `http://localhost:8080` e se o dev server do Vite está ativo (proxy `/api`). Com Docker, use a porta **8082** para o painel. Use **Tentar novamente** na tela de erro.
- **`Port 8080 was already in use`:** outro processo (outra instância do Spring, Docker, IDE) já usa a porta. Encerre esse processo ou suba a API em outra porta, por exemplo `mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"` (e ajuste o proxy do Vite em `frontend/vite.config.ts` para o mesmo host/porta). No Windows, para achar o PID: `netstat -ano | findstr :8080` e depois `taskkill /PID <pid> /F`.
- **Falha ao subir o backend:** verifique se os seis CSV obrigatórios existem no caminho de `novashop.csv-base-path` (`pedidos`, `clientes`, `itens_pedido`, `produtos`, `avaliacoes`, `tickets_suporte`).
- **CORS:** em desenvolvimento, o frontend usa o proxy; chamadas diretas do navegador à API exigiriam ajuste em `WebConfig` / `@CrossOrigin`.

## Segurança

O case assume **uso local ou rede confiável**. Se a API for exposta na internet, adote **autenticação**, **HTTPS**, **rede privada** ou **API Gateway**; o estado atual não implementa auth de propósito.

## Testes (backend)

- **Unitários:** JUnit 5 + AssertJ, sem subir o Spring — analisadores (`OrderStatusAnalyzer`, `SegmentTicketAnalyzer`, …), utilitários (`WelchTTestUtil`, `ReceitaAlocadaPorLinha`, `ParseUtil`, `CsvLineParser`) e fixtures em `src/test/java/com/novashop/testsupport/DatasetFixtures.java`.
- **Integração:** `AnalysisControllerTest` (`@Tag("integration")`) sobe o contexto Spring e chama `GET /api/analysis/report` usando CSV mínimos em **`backend/src/test/resources/fixtures/`** (via `@DynamicPropertySource`), sem depender dos CSV da raiz do repositório.

```bash
cd backend
mvn test
# ou verificação completa (Spotless + relatório JaCoCo):
mvn verify
```

Após `mvn verify`, o relatório de cobertura fica em **`backend/target/site/jacoco/index.html`** (agente JaCoCo ligado aos testes; sem gate de cobertura mínima no CI).

## Testes no frontend (Vitest)

```bash
cd frontend
npm ci
npm test
```

Há testes de componente com **Vitest** + **Testing Library** (ex.: `App`, `Question1Status`). O pacote **Recharts** é substituído por um stub em testes (`vite.config.ts` → `test.alias`), evitando ruído no stderr. `npm run test:watch` mantém o modo observação.

## E2E opcional (Playwright)

Smoke test em `frontend/e2e/smoke.spec.ts` — **desligado por padrão** no CI. Para rodar localmente com a stack no ar:

```bash
docker compose up --build
# outro terminal:
cd frontend
npx playwright install
set E2E=1
set PLAYWRIGHT_BASE_URL=http://127.0.0.1:8082
npm run test:e2e
```

(No PowerShell use `$env:E2E=1` e `$env:PLAYWRIGHT_BASE_URL=...`.)

## Formato e lint

| Área | Ferramenta |
|------|------------|
| Java | **Spotless** (Google Java Format) + **JaCoCo** (relatório em `verify`) |
| Frontend | **Prettier** (`npm run format` / `npm run format:check`) + **ESLint** (`npm run lint`) |

## Integração contínua

Workflow **GitHub Actions** em [`.github/workflows/ci.yml`](.github/workflows/ci.yml):

- **Backend:** `mvn verify` (testes + JaCoCo + Spotless).
- **Frontend:** `npm ci`, `npm run format:check`, `npm run lint`, `npm test`, `npm run build`.
- **Docker:** `docker compose build` na raiz (valida `Dockerfile` do backend e do frontend).

---

