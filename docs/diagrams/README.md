# Diagramas PlantUML

Arquivos `.puml` desta pasta podem ser visualizados ou exportados assim:

## Opção A — VS Code / Cursor

1. Instale a extensão **PlantUML** (por exemplo, *jebbs.plantuml*).
2. Abra um `.puml` e use **Preview Current Diagram** (atalho configurável na extensão).

## Opção B — Linha de comando (Java + PlantUML)

```bash
# Exemplo: gerar PNG para todos os diagramas (ajuste o caminho do .jar)
java -jar plantuml.jar -tpng docs/diagrams/*.puml
```

Baixe `plantuml.jar` em [plantuml.com/download](https://plantuml.com/download).

## Opção C — Serviço online

Cole o conteúdo do `.puml` em [plantuml.com/plantuml](https://www.plantuml.com/plantuml/uml/) (ou use a URL codificada gerada pelo plugin).

## Índice dos diagramas

| Arquivo | Conteúdo |
|---------|----------|
| `01-arquitetura-geral.puml` | Usuário, React, proxy, Spring Boot e CSV |
| `02-classes-facade-solid.puml` | Facade, interfaces e implementações |
| `03-sequencia-relatorio.puml` | Sequência do GET `/api/analysis/report` |
| `04-modelo-dados-csv.puml` | ER simplificado das tabelas CSV |
| `05-diagrama-pacotes.puml` | **Pacotes** Java (`com.novashop` e subpacotes) |
| `06-diagrama-implementacao.puml` | **Realização** das interfaces (loader, dataset, analisadores) |
| `07-casos-de-uso.puml` | **Casos de uso** do dashboard e da API |
| `08-requisitos.puml` | **Requisitos** funcionais e não funcionais + rastreabilidade com UCs |
| `09-diagrama-implantacao.puml` | **Implantação** — navegador, Vite, Spring Boot, CSV e nota de produção |

> O diagrama de requisitos usa a sintaxe nativa de *requirement* do PlantUML (versões recentes do `.jar` / servidor).
