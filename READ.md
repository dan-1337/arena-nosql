# Arena: Sistema de Gerenciamento de Campeonatos de E-sports (MongoDB)

Aplicação console em Java + Maven integrada ao banco de dados NoSQL **MongoDB**, desenvolvida para a disciplina de Banco de Dados II (TADS - UDESC/CCT).

## Modelagem NoSQL

O banco `arena_campeonatos` utiliza o modelo orientado a documentos com 3 coleções:
- **`equipes`**: dados cadastrais das equipes (`nome`, `tag` única).
- **`campeonatos`**: dados do torneio (`nome` único, `premiacao`) com array embutido **`inscricoes`** (`id_equipe`, `colocacao`, `premiacao_recebida`).
- **`partidas`**: súmulas dos confrontos referenciando `id_campeonato` e agrupando mandante/visitante nos subdocumentos `equipe_a` e `equipe_b`.

---

## Pré-requisitos

- **Java JDK 17** ou superior
- **Apache Maven 3.8+**
- **MongoDB 6.0+** (instalação local ou via Docker) e **MongoDB Shell (`mongosh`)**

---

## 1. Subir o servidor MongoDB

**Opção A — Via Docker (recomendado):**
```bash
docker run -d --name arena-mongo -p 27017:27017 mongo:7