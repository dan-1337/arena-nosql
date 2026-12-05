const dbArena = db.getSiblingDB("arena_campeonatos");

const colecoesExistentes = dbArena.getCollectionNames();
if (!colecoesExistentes.includes("equipes")) dbArena.createCollection("equipes");
if (!colecoesExistentes.includes("campeonatos")) dbArena.createCollection("campeonatos");
if (!colecoesExistentes.includes("partidas")) dbArena.createCollection("partidas");

dbArena.equipes.createIndex(
    { tag: 1 },
    { name: "idx_equipe_tag_unico", unique: true, collation: { locale: "pt", strength: 2 } }
);
dbArena.campeonatos.createIndex(
    { nome: 1 },
    { name: "idx_campeonato_nome_unico", unique: true, collation: { locale: "pt", strength: 2 } }
);
dbArena.partidas.createIndex({ id_campeonato: 1 }, { name: "idx_partidas_campeonato" });
dbArena.partidas.createIndex({ "equipe_a.id_equipe": 1 }, { name: "idx_partidas_equipe_a" });
dbArena.partidas.createIndex({ "equipe_b.id_equipe": 1 }, { name: "idx_partidas_equipe_b" });


dbArena.partidas.deleteMany({});
dbArena.campeonatos.deleteMany({});
dbArena.equipes.deleteMany({});

const resEquipes = dbArena.equipes.insertMany([
    { nome: "FURIA Esports",   tag: "FUR"  },
    { nome: "MIBR",            tag: "MIBR" },
    { nome: "paiN Gaming",     tag: "PNG"  },
    { nome: "LOUD",            tag: "LOUD" },
    { nome: "Imperial Esports", tag: "IMP" },
    { nome: "Fluxo",           tag: "FLX"  },
    { nome: "RED Canids",      tag: "RED"  },
    { nome: "Legacy",          tag: "LGC"  },
    { nome: "Team Liquid",     tag: "TL"   },
    { nome: "Vivo Keyd Stars", tag: "VKS"  }
]);

const idFuria    = resEquipes.insertedIds[0];
const idMibr     = resEquipes.insertedIds[1];
const idPain     = resEquipes.insertedIds[2];
const idLoud     = resEquipes.insertedIds[3];
const idImperial = resEquipes.insertedIds[4];
const idFluxo    = resEquipes.insertedIds[5];
const idRed      = resEquipes.insertedIds[6];
const idLegacy   = resEquipes.insertedIds[7];
const idLiquid   = resEquipes.insertedIds[8];

const resCampeonatos = dbArena.campeonatos.insertMany([
    {
        nome: "Copa Arena CS2 2026",
        premiacao: 100000.0,
        inscricoes: [
            { id_equipe: idFuria,    colocacao: 1, premiacao_recebida: 60000.0 },
            { id_equipe: idPain,     colocacao: 2, premiacao_recebida: 25000.0 },
            { id_equipe: idMibr,     colocacao: 3, premiacao_recebida: 10000.0 },
            { id_equipe: idImperial, colocacao: 4, premiacao_recebida: 5000.0  }
        ]
    },
    {
        nome: "Major Brasileiro 2026",
        premiacao: 250000.0,
        inscricoes: [
            { id_equipe: idLoud,  colocacao: 1, premiacao_recebida: 120000.0 },
            { id_equipe: idFuria, colocacao: 2, premiacao_recebida: 60000.0  },
            { id_equipe: idPain,  colocacao: 3, premiacao_recebida: 30000.0  },
            { id_equipe: idFluxo, colocacao: 0, premiacao_recebida: 0.0      },
            { id_equipe: idRed,   colocacao: 0, premiacao_recebida: 0.0      }
        ]
    },
    {
        nome: "Invitational Joinville",
        premiacao: 25000.0,
        inscricoes: [
            { id_equipe: idImperial, colocacao: 0, premiacao_recebida: 0.0 },
            { id_equipe: idFluxo,    colocacao: 0, premiacao_recebida: 0.0 },
            { id_equipe: idLegacy,   colocacao: 0, premiacao_recebida: 0.0 },
            { id_equipe: idLiquid,   colocacao: 0, premiacao_recebida: 0.0 }
        ]
    },
    {
        nome: "Open Qualifier Sul",
        premiacao: 10000.0,
        inscricoes: []
    }
]);

const idCopaArena     = resCampeonatos.insertedIds[0];
const idMajorBrasil   = resCampeonatos.insertedIds[1];
const idInvitational  = resCampeonatos.insertedIds[2];

dbArena.partidas.insertMany([
    {
        id_campeonato: idCopaArena,
        equipe_a: { id_equipe: idFuria,    placar: 2 },
        equipe_b: { id_equipe: idImperial, placar: 0 }
    },
    {
        id_campeonato: idCopaArena,
        equipe_a: { id_equipe: idPain,     placar: 2 },
        equipe_b: { id_equipe: idMibr,     placar: 1 }
    },
    {
        id_campeonato: idCopaArena,
        equipe_a: { id_equipe: idMibr,     placar: 2 },
        equipe_b: { id_equipe: idImperial, placar: 1 }
    },
    {
        id_campeonato: idCopaArena,
        equipe_a: { id_equipe: idFuria,    placar: 3 },
        equipe_b: { id_equipe: idPain,     placar: 1 }
    },

    {
        id_campeonato: idMajorBrasil,
        equipe_a: { id_equipe: idLoud,  placar: 2 },
        equipe_b: { id_equipe: idRed,   placar: 0 }
    },
    {
        id_campeonato: idMajorBrasil,
        equipe_a: { id_equipe: idFuria, placar: 2 },
        equipe_b: { id_equipe: idFluxo, placar: 1 }
    },
    {
        id_campeonato: idMajorBrasil,
        equipe_a: { id_equipe: idPain,  placar: 2 },
        equipe_b: { id_equipe: idRed,   placar: 1 }
    },
    {
        id_campeonato: idMajorBrasil,
        equipe_a: { id_equipe: idLoud,  placar: 2 },
        equipe_b: { id_equipe: idPain,  placar: 0 }
    },
    {
        id_campeonato: idMajorBrasil,
        equipe_a: { id_equipe: idLoud,  placar: 3 },
        equipe_b: { id_equipe: idFuria, placar: 2 }
    },

    {
        id_campeonato: idInvitational,
        equipe_a: { id_equipe: idImperial, placar: 2 },
        equipe_b: { id_equipe: idLegacy,   placar: 1 }
    },
    {
        id_campeonato: idInvitational,
        equipe_a: { id_equipe: idFluxo,    placar: 1 },
        equipe_b: { id_equipe: idLiquid,   placar: 2 }
    },
    {
        id_campeonato: idInvitational,
        equipe_a: { id_equipe: idImperial, placar: 1 },
        equipe_b: { id_equipe: idLiquid,   placar: 1 }
    }
]);

print("==================================================");
print(" Banco 'arena_campeonatos' populado com sucesso!");
print("==================================================");
print(" Equipes inseridas:     " + dbArena.equipes.countDocuments());
print(" Campeonatos inseridos: " + dbArena.campeonatos.countDocuments());
print(" Partidas inseridas:    " + dbArena.partidas.countDocuments());
print("==================================================");