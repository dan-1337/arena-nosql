# Arena: Sistema de Gerenciamento de Campeonatos de E-sports (MongoDB)

Aplicação console em Java + Maven integrada ao banco de dados NoSQL **MongoDB**, desenvolvida para a disciplina de Banco de Dados II (TADS - UDESC/CCT).

## Modelagem NoSQL

O banco `arena_campeonatos` utiliza o modelo orientado a documentos com 3 coleções:

- **`equipes`**: dados cadastrais das equipes (`nome`, `tag` única com collation insensível a maiúsculas/minúsculas).
- **`campeonatos`**: dados do torneio (`nome` único, `premiacao`) com array embutido **`inscricoes`** (`id_equipe`, `colocacao`, `premiacao_recebida`).
- **`partidas`**: súmulas dos confrontos referenciando `id_campeonato` e agrupando mandante/visitante nos subdocumentos `equipe_a` e `equipe_b`.

## Estrutura do Projeto

```text
arena-nosql/
├── .gitignore
├── pom.xml
├── README.md
├── scripts/
│   ├── init_db.js
│   └── dump_db.js
└── src/
    └── main/
        └── java/
            └── SistemaCampeonato.java
```

---

## Pré-requisitos

- **Java JDK 17** ou superior
- **Apache Maven 3.8+**
- **MongoDB 6.0+** (instalação local ou via Docker)
- **MongoDB Shell (`mongosh`)**
- **MongoDB Database Tools** (`mongodump` e `mongorestore`, necessários apenas para gerar/restaurar dumps)

---

## 1. Subir o servidor MongoDB

**Opção A — Via Docker (recomendado):**
```bash
docker run -d --name arena-mongo -p 27017:27017 mongo:7
```

**Opção B — Instalação local:**
Certifique-se de que o serviço `mongod` esteja rodando na porta padrão `27017` (`mongodb://localhost:27017`).

---

## 2. Criar e popular o banco de dados

Na raiz do repositório, execute primeiro o script de estrutura (`init_db.js`) e, em seguida, o script de carga completa (`dump_db.js`):

### Linux / macOS
```bash
mongosh < scripts/init_db.js
mongosh < scripts/dump_db.js
```

### Windows (PowerShell)
```powershell
Get-Content scripts/init_db.js | mongosh
Get-Content scripts/dump_db.js | mongosh
```

### Via Docker (sem `mongosh` instalado no host)
```bash
docker exec -i arena-mongo mongosh < scripts/init_db.js
docker exec -i arena-mongo mongosh < scripts/dump_db.js
```
---

## 3. Compilar e executar a aplicação

Na raiz do repositório:

```bash
mvn clean compile exec:java
```

### Variáveis de ambiente opcionais

Por padrão, a aplicação conecta em `mongodb://localhost:27017` no banco `arena_campeonatos`. Caso o servidor esteja em outro endereço ou porta, defina as variáveis antes de executar:

**Linux / macOS:**
```bash
export MONGO_URI="mongodb://usuario:senha@host:27017"
export MONGO_DB="arena_campeonatos"
mvn exec:java
```

**Windows (PowerShell):**
```powershell
$env:MONGO_URI="mongodb://usuario:senha@host:27017"
$env:MONGO_DB="arena_campeonatos"
mvn exec:java
```