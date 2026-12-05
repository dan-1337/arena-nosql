// Script de inicialização do banco NoSQL (MongoDB) - Projeto Arena
// Execução: mongosh < scripts/init_db.js

const dbArena = db.getSiblingDB("arena_campeonatos");

// Reinicia o banco para garantir execução idempotente
dbArena.dropDatabase();

// 1. Coleção: equipes
dbArena.createCollection("equipes", {
    validator: {
        $jsonSchema: {
            bsonType: "object",
            required: ["nome", "tag"],
            properties: {
                nome: {
                    bsonType: "string",
                    minLength: 1,
                    maxLength: 100,
                    description: "Nome oficial da equipe (obrigatório)"
                },
                tag: {
                    bsonType: "string",
                    minLength: 1,
                    maxLength: 10,
                    description: "Sigla/TAG única da equipe (obrigatória)"
                }
            }
        }
    }
});

dbArena.equipes.createIndex(
    { tag: 1 },
    {
        name: "idx_equipe_tag_unico",
        unique: true,
        collation: { locale: "pt", strength: 2 }
    }
);

// 2. Coleção: campeonatos (com subdocumentos de inscrições embutidos)
dbArena.createCollection("campeonatos", {
    validator: {
        $jsonSchema: {
            bsonType: "object",
            required: ["nome", "premiacao", "inscricoes"],
            properties: {
                nome: {
                    bsonType: "string",
                    minLength: 1,
                    maxLength: 100,
                    description: "Nome único do torneio (obrigatório)"
                },
                premiacao: {
                    bsonType: ["double", "int", "long"],
                    minimum: 0,
                    description: "Valor total do teto de premiação"
                },
                inscricoes: {
                    bsonType: "array",
                    description: "Lista de equipes inscritas no campeonato",
                    items: {
                        bsonType: "object",
                        required: ["id_equipe", "colocacao", "premiacao_recebida"],
                        properties: {
                            id_equipe: { bsonType: "objectId" },
                            colocacao: { bsonType: ["int", "long"], minimum: 0 },
                            premiacao_recebida: { bsonType: ["double", "int", "long"], minimum: 0 }
                        }
                    }
                }
            }
        }
    }
});

dbArena.campeonatos.createIndex(
    { nome: 1 },
    {
        name: "idx_campeonato_nome_unico",
        unique: true,
        collation: { locale: "pt", strength: 2 }
    }
);

// 3. Coleção: partidas
dbArena.createCollection("partidas", {
    validator: {
        $jsonSchema: {
            bsonType: "object",
            required: ["id_campeonato", "equipe_a", "equipe_b"],
            properties: {
                id_campeonato: { bsonType: "objectId" },
                equipe_a: {
                    bsonType: "object",
                    required: ["id_equipe", "placar"],
                    properties: {
                        id_equipe: { bsonType: "objectId" },
                        placar: { bsonType: ["int", "long"], minimum: 0 }
                    }
                },
                equipe_b: {
                    bsonType: "object",
                    required: ["id_equipe", "placar"],
                    properties: {
                        id_equipe: { bsonType: "objectId" },
                        placar: { bsonType: ["int", "long"], minimum: 0 }
                    }
                }
            }
        }
    }
});

dbArena.partidas.createIndex({ id_campeonato: 1 }, { name: "idx_partidas_campeonato" });
dbArena.partidas.createIndex({ "equipe_a.id_equipe": 1 }, { name: "idx_partidas_equipe_a" });
dbArena.partidas.createIndex({ "equipe_b.id_equipe": 1 }, { name: "idx_partidas_equipe_b" });

// ==================== MASSA DE DADOS INICIAL ====================

const resEquipes = dbArena.equipes.insertMany([
    { nome: "FURIA Esports", tag: "FUR" },
    { nome: "MIBR", tag: "MIBR" },
    { nome: "paiN Gaming", tag: "PNG" },
    { nome: "LOUD", tag: "LOUD" }
]);

const idFuria = resEquipes.insertedIds[0];
const idMibr  = resEquipes.insertedIds[1];
const idPain  = resEquipes.insertedIds[2];
const idLoud  = resEquipes.insertedIds[3];

const resCampeonatos = dbArena.campeonatos.insertMany([
    {
        nome: "Copa Arena CS2 2026",
        premiacao: 100000.0,
        inscricoes: [
            { id_equipe: idFuria, colocacao: 1, premiacao_recebida: 60000.0 },
            { id_equipe: idPain,  colocacao: 2, premiacao_recebida: 30000.0 },
            { id_equipe: idMibr,  colocacao: 3, premiacao_recebida: 10000.0 }
        ]
    },
    {
        nome: "Invitational Joinville",
        premiacao: 25000.0,
        inscricoes: [
            { id_equipe: idLoud, colocacao: 0, premiacao_recebida: 0.0 },
            { id_equipe: idPain, colocacao: 0, premiacao_recebida: 0.0 }
        ]
    }
]);

const idCopaArena = resCampeonatos.insertedIds[0];

dbArena.partidas.insertMany([
    {
        id_campeonato: idCopaArena,
        equipe_a: { id_equipe: idFuria, placar: 2 },
        equipe_b: { id_equipe: idMibr,  placar: 0 }
    },
    {
        id_campeonato: idCopaArena,
        equipe_a: { id_equipe: idFuria, placar: 2 },
        equipe_b: { id_equipe: idPain,  placar: 1 }
    }
]);

print("Banco 'arena_campeonatos' criado e populado com sucesso!");