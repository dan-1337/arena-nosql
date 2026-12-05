import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Collation;
import com.mongodb.client.model.CollationStrength;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SistemaCampeonato {

    private static final String MONGO_URI = System.getenv().getOrDefault("MONGO_URI", "mongodb://localhost:27017");
    private static final String NOME_BANCO = System.getenv().getOrDefault("MONGO_DB", "arena_campeonatos");

    private static final Collation COLLATION_PT_CI = Collation.builder()
            .locale("pt")
            .collationStrength(CollationStrength.SECONDARY)
            .build();

    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static MongoCollection<Document> colEquipes;
    private static MongoCollection<Document> colCampeonatos;
    private static MongoCollection<Document> colPartidas;

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        if (!inicializarBanco()) {
            return;
        }

        int opcao = -1;
        try {
            while (opcao != 0) {
                limparTela();
                System.out.println("==================================================");
                System.out.println("       ARENA: SISTEMA DE CAMPEONATOS (NoSQL)      ");
                System.out.println("==================================================");
                System.out.println("[ EQUIPE ]");
                System.out.println("  1. Cadastrar Equipe");
                System.out.println("  2. Listar Equipes");
                System.out.println("  3. Atualizar Equipe");
                System.out.println("  4. Remover Equipe");
                System.out.println("\n[ CAMPEONATO ]");
                System.out.println("  5. Cadastrar Campeonato");
                System.out.println("  6. Listar Campeonatos");
                System.out.println("  7. Atualizar Campeonato");
                System.out.println("  8. Remover Campeonato");
                System.out.println("\n[ PROCESSOS ]");
                System.out.println("  9. Inscrever Equipe em um Torneio");
                System.out.println(" 10. Registrar Partida (Súmula)");
                System.out.println(" 11. Registrar Resultado do Torneio (Colocação/Prêmio)");
                System.out.println("\n[ RELATÓRIOS ]");
                System.out.println(" 12. Equipes Inscritas");
                System.out.println(" 13. Financeiro (Faturamento por Equipe)");
                System.out.println(" 14. Histórico e Classificação dos Campeonatos");
                System.out.println(" 15. Tabela de Classificação de um Campeonato");
                System.out.println("\n  0. Sair");
                System.out.println("==================================================");
                System.out.print("Escolha uma opção: ");

                try {
                    String entrada = scanner.nextLine().trim();
                    if (entrada.isEmpty()) continue;
                    opcao = Integer.parseInt(entrada);
                    processarOpcao(opcao);
                } catch (NumberFormatException e) {
                    System.out.println("\nOpção inválida! Digite apenas números.");
                    pausarParaContinuar();
                } catch (Exception e) {
                    System.out.println("\nErro na execução: " + e.getMessage());
                    pausarParaContinuar();
                }
            }
        } finally {
            if (mongoClient != null) {
                mongoClient.close();
            }
        }
    }

    private static void processarOpcao(int opcao) {
        switch (opcao) {
            case 1: cadastrarEquipe(); break;
            case 2: listarEquipesComPausa(); break;
            case 3: atualizarEquipe(); break;
            case 4: removerEquipe(); break;
            case 5: cadastrarCampeonato(); break;
            case 6: listarCampeonatosComPausa(); break;
            case 7: atualizarCampeonato(); break;
            case 8: removerCampeonato(); break;
            case 9: inscreverEquipe(); break;
            case 10: registrarPartida(); break;
            case 11: registrarResultadoPremicao(); break;
            case 12: relatorioEquipesInscritas(); break;
            case 13: relatorioFinanceiroParticipacao(); break;
            case 14: relatorioHistoricoCampeonatos(); break;
            case 15: relatorioTabelaCampeonato(); break;
            case 0:
                limparTela();
                System.out.println("Saindo do sistema. Até logo!");
                break;
            default:
                System.out.println("\nOpção inexistente!");
                pausarParaContinuar();
        }
    }

    private static boolean inicializarBanco() {
        try {
            mongoClient = MongoClients.create(MONGO_URI);
            database = mongoClient.getDatabase(NOME_BANCO);

            database.runCommand(new Document("ping", 1));

            colEquipes = database.getCollection("equipes");
            colCampeonatos = database.getCollection("campeonatos");
            colPartidas = database.getCollection("partidas");

            colEquipes.createIndex(
                    Indexes.ascending("tag"),
                    new IndexOptions()
                            .name("idx_equipe_tag_unico")
                            .unique(true)
                            .collation(COLLATION_PT_CI)
            );
            colCampeonatos.createIndex(
                    Indexes.ascending("nome"),
                    new IndexOptions()
                            .name("idx_campeonato_nome_unico")
                            .unique(true)
                            .collation(COLLATION_PT_CI)
            );
            colPartidas.createIndex(Indexes.ascending("id_campeonato"), new IndexOptions().name("idx_partidas_campeonato"));
            colPartidas.createIndex(Indexes.ascending("equipe_a.id_equipe"), new IndexOptions().name("idx_partidas_equipe_a"));
            colPartidas.createIndex(Indexes.ascending("equipe_b.id_equipe"), new IndexOptions().name("idx_partidas_equipe_b"));

            return true;
        } catch (Exception e) {
            System.out.println("Erro ao conectar no MongoDB (" + MONGO_URI + "): " + e.getMessage());
            System.out.println("Verifique se o serviço do MongoDB está em execução.");
            return false;
        }
    }

    private static void limparTela() {
        for (int i = 0; i < 50; i++) System.out.println();
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void pausarParaContinuar() {
        System.out.println("\n--------------------------------------------------");
        System.out.print("Pressione [ENTER] para voltar ao menu principal...");
        scanner.nextLine();
    }

    private static double toDouble(Object valor) {
        return valor instanceof Number ? ((Number) valor).doubleValue() : 0.0;
    }

    private static int toInt(Object valor) {
        return valor instanceof Number ? ((Number) valor).intValue() : 0;
    }

    private static ObjectId buscarIdEquipePorTag(String tag) {
        Document doc = colEquipes.find(Filters.eq("tag", tag))
                .collation(COLLATION_PT_CI)
                .projection(Projections.include("_id"))
                .first();
        return doc != null ? doc.getObjectId("_id") : null;
    }

    private static ObjectId buscarIdCampeonatoPorNome(String nome) {
        Document doc = colCampeonatos.find(Filters.eq("nome", nome))
                .collation(COLLATION_PT_CI)
                .projection(Projections.include("_id"))
                .first();
        return doc != null ? doc.getObjectId("_id") : null;
    }

    private static boolean verificarInscricao(ObjectId idCamp, ObjectId idEquipe) {
        long count = colCampeonatos.countDocuments(
                Filters.and(
                        Filters.eq("_id", idCamp),
                        Filters.eq("inscricoes.id_equipe", idEquipe)
                )
        );
        return count > 0;
    }

    private static boolean campeonatoPossuiResultados(ObjectId idCamp) {
        long count = colCampeonatos.countDocuments(
                Filters.and(
                        Filters.eq("_id", idCamp),
                        Filters.or(
                                Filters.gt("inscricoes.colocacao", 0),
                                Filters.gt("inscricoes.premiacao_recebida", 0.0)
                        )
                )
        );
        return count > 0;
    }

    private static void renderizarTabelaEquipes() {
        System.out.printf("%-25s | %-10s%n", "NOME DA EQUIPE", "TAG");
        System.out.println("--------------------------+-----------");
        for (Document doc : colEquipes.find().sort(Sorts.ascending("nome"))) {
            System.out.printf("%-25s | %-10s%n", doc.getString("nome"), "[" + doc.getString("tag") + "]");
        }
    }

    private static void renderizarTabelaCampeonatos() {
        System.out.printf("%-32s | %-15s%n", "NOME DO CAMPEONATO", "PREMIAÇÃO (TETO)");
        System.out.println("---------------------------------+----------------");
        for (Document doc : colCampeonatos.find().sort(Sorts.ascending("nome"))) {
            System.out.printf("%-32s | R$ %,12.2f%n", doc.getString("nome"), toDouble(doc.get("premiacao")));
        }
    }

    // ==================== CRUD EQUIPE ====================

    private static void cadastrarEquipe() {
        limparTela();
        System.out.println(">>> CADASTRAR EQUIPE <<<");
        System.out.print("Nome da Equipe: ");
        String nome = scanner.nextLine().trim();
        System.out.print("TAG da Equipe (ex: LOUD): ");
        String tag = scanner.nextLine().trim();

        if (nome.isEmpty() || tag.isEmpty()) {
            System.out.println("\nERRO: Nome e TAG são obrigatórios!");
            pausarParaContinuar();
            return;
        }

        try {
            Document equipe = new Document("nome", nome).append("tag", tag);
            colEquipes.insertOne(equipe);
            System.out.println("\n✓ Equipe cadastrada com sucesso!");
        } catch (MongoWriteException e) {
            if (e.getError().getCode() == 11000) {
                System.out.println("\nERRO: Já existe uma equipe com essa TAG!");
            } else {
                System.out.println("\nERRO ao cadastrar equipe: " + e.getMessage());
            }
        }
        pausarParaContinuar();
    }

    private static void listarEquipesComPausa() {
        limparTela();
        System.out.println(">>> EQUIPES CADASTRADAS <<<");
        renderizarTabelaEquipes();
        pausarParaContinuar();
    }

    private static void atualizarEquipe() {
        limparTela();
        System.out.println(">>> ATUALIZAR EQUIPE <<<");
        renderizarTabelaEquipes();
        System.out.println("--------------------------------------------------");
        System.out.print("Digite a TAG da equipe que deseja atualizar: ");
        ObjectId id = buscarIdEquipePorTag(scanner.nextLine().trim());

        if (id == null) {
            System.out.println("\nEquipe não encontrada.");
            pausarParaContinuar();
            return;
        }

        System.out.print("Novo Nome: ");
        String nome = scanner.nextLine().trim();
        System.out.print("Nova TAG: ");
        String novaTag = scanner.nextLine().trim();

        if (nome.isEmpty() || novaTag.isEmpty()) {
            System.out.println("\nERRO: Nome e TAG não podem ficar vazios!");
            pausarParaContinuar();
            return;
        }

        try {
            colEquipes.updateOne(
                    Filters.eq("_id", id),
                    Updates.combine(Updates.set("nome", nome), Updates.set("tag", novaTag))
            );
            System.out.println("\n✓ Equipe atualizada!");
        } catch (MongoWriteException e) {
            if (e.getError().getCode() == 11000) {
                System.out.println("\nERRO: Já existe outra equipe usando essa TAG.");
            } else {
                System.out.println("\nERRO ao atualizar equipe: " + e.getMessage());
            }
        }
        pausarParaContinuar();
    }

    private static void removerEquipe() {
        limparTela();
        System.out.println(">>> REMOVER EQUIPE <<<");
        renderizarTabelaEquipes();
        System.out.println("--------------------------------------------------");
        System.out.print("Digite a TAG da equipe para remover: ");
        ObjectId id = buscarIdEquipePorTag(scanner.nextLine().trim());

        if (id == null) {
            System.out.println("\nEquipe não encontrada.");
            pausarParaContinuar();
            return;
        }

        long vinculosInscricao = colCampeonatos.countDocuments(Filters.eq("inscricoes.id_equipe", id));
        long vinculosPartida = colPartidas.countDocuments(
                Filters.or(
                        Filters.eq("equipe_a.id_equipe", id),
                        Filters.eq("equipe_b.id_equipe", id)
                )
        );

        if (vinculosInscricao > 0 || vinculosPartida > 0) {
            System.out.println("\nERRO DE INTEGRIDADE: Esta equipe não pode ser removida pois já possui vínculo com inscrições ou partidas!");
            pausarParaContinuar();
            return;
        }

        colEquipes.deleteOne(Filters.eq("_id", id));
        System.out.println("\n✓ Equipe removida com sucesso!");
        pausarParaContinuar();
    }

    // ==================== CRUD CAMPEONATO ====================

    private static void cadastrarCampeonato() {
        limparTela();
        System.out.println(">>> CADASTRAR CAMPEONATO <<<");
        System.out.print("Nome do Torneio: ");
        String nome = scanner.nextLine().trim();
        System.out.print("Premiação Total do Evento (R$): ");

        if (nome.isEmpty()) {
            System.out.println("\nERRO: O nome do torneio é obrigatório!");
            pausarParaContinuar();
            return;
        }

        try {
            double premiacao = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            if (premiacao < 0) throw new NumberFormatException();

            Document campeonato = new Document("nome", nome)
                    .append("premiacao", premiacao)
                    .append("inscricoes", Collections.emptyList());
            colCampeonatos.insertOne(campeonato);
            System.out.println("\n✓ Campeonato cadastrado!");
        } catch (NumberFormatException e) {
            System.out.println("\nValor de premiação inválido!");
        } catch (MongoWriteException e) {
            if (e.getError().getCode() == 11000) {
                System.out.println("\nERRO: Já existe um campeonato com esse nome!");
            } else {
                System.out.println("\nERRO ao cadastrar campeonato: " + e.getMessage());
            }
        }
        pausarParaContinuar();
    }

    private static void listarCampeonatosComPausa() {
        limparTela();
        System.out.println(">>> CAMPEONATOS CADASTRADOS <<<");
        renderizarTabelaCampeonatos();
        pausarParaContinuar();
    }

    private static void atualizarCampeonato() {
        limparTela();
        System.out.println(">>> ATUALIZAR CAMPEONATO <<<");
        renderizarTabelaCampeonatos();
        System.out.println("--------------------------------------------------");
        System.out.print("Digite o NOME do campeonato que deseja atualizar: ");
        ObjectId id = buscarIdCampeonatoPorNome(scanner.nextLine().trim());

        if (id == null) {
            System.out.println("\nCampeonato não encontrado.");
            pausarParaContinuar();
            return;
        }

        System.out.print("Novo Nome do Campeonato: ");
        String nome = scanner.nextLine().trim();
        System.out.print("Nova Premiação Total (R$): ");

        if (nome.isEmpty()) {
            System.out.println("\nERRO: O nome do campeonato não pode ficar vazio!");
            pausarParaContinuar();
            return;
        }

        try {
            double premiacao = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            if (premiacao < 0) throw new NumberFormatException();

            colCampeonatos.updateOne(
                    Filters.eq("_id", id),
                    Updates.combine(Updates.set("nome", nome), Updates.set("premiacao", premiacao))
            );
            System.out.println("\n✓ Campeonato atualizado com sucesso!");
        } catch (NumberFormatException e) {
            System.out.println("\nValor de premiação inválido!");
        } catch (MongoWriteException e) {
            if (e.getError().getCode() == 11000) {
                System.out.println("\nERRO: Já existe outro campeonato usando esse nome.");
            } else {
                System.out.println("\nERRO ao atualizar campeonato: " + e.getMessage());
            }
        }
        pausarParaContinuar();
    }

    private static void removerCampeonato() {
        limparTela();
        System.out.println(">>> REMOVER CAMPEONATO <<<");
        renderizarTabelaCampeonatos();
        System.out.println("--------------------------------------------------");
        System.out.print("Digite o NOME do campeonato para remover: ");
        ObjectId id = buscarIdCampeonatoPorNome(scanner.nextLine().trim());

        if (id == null) {
            System.out.println("\nCampeonato não encontrado.");
            pausarParaContinuar();
            return;
        }

        Document camp = colCampeonatos.find(Filters.eq("_id", id)).first();
        List<Document> inscricoes = camp != null ? camp.getList("inscricoes", Document.class) : Collections.emptyList();
        long qtdPartidas = colPartidas.countDocuments(Filters.eq("id_campeonato", id));

        if ((inscricoes != null && !inscricoes.isEmpty()) || qtdPartidas > 0) {
            System.out.println("\nERRO DE INTEGRIDADE: Este campeonato já possui equipes inscritas ou partidas realizadas e não pode ser apagado.");
            pausarParaContinuar();
            return;
        }

        colCampeonatos.deleteOne(Filters.eq("_id", id));
        System.out.println("\n✓ Campeonato removido com sucesso!");
        pausarParaContinuar();
    }

    // ==================== PROCESSOS ====================

    private static void inscreverEquipe() {
        limparTela();
        System.out.println(">>> INSCREVER EQUIPE <<<");
        renderizarTabelaCampeonatos();
        System.out.println();
        renderizarTabelaEquipes();
        System.out.println("--------------------------------------------------");

        System.out.print("Digite o NOME do Campeonato: ");
        ObjectId idCamp = buscarIdCampeonatoPorNome(scanner.nextLine().trim());
        System.out.print("Digite a TAG da Equipe: ");
        ObjectId idEquipe = buscarIdEquipePorTag(scanner.nextLine().trim());

        if (idCamp == null || idEquipe == null) {
            System.out.println("\nErro: Campeonato ou Equipe não encontrados! Verifique a ortografia.");
            pausarParaContinuar();
            return;
        }

        if (campeonatoPossuiResultados(idCamp)) {
            System.out.println("\nERRO: Este campeonato já possui colocações ou premiações registradas e não aceita novas inscrições!");
            pausarParaContinuar();
            return;
        }

        if (verificarInscricao(idCamp, idEquipe)) {
            System.out.println("\nA equipe já está inscrita neste campeonato.");
            pausarParaContinuar();
            return;
        }

        Document novaInscricao = new Document("id_equipe", idEquipe)
                .append("colocacao", 0)
                .append("premiacao_recebida", 0.0);

        colCampeonatos.updateOne(
                Filters.eq("_id", idCamp),
                Updates.push("inscricoes", novaInscricao)
        );
        System.out.println("\n✓ Equipe inscrita com sucesso no torneio!");
        pausarParaContinuar();
    }

    private static void registrarPartida() {
        limparTela();
        System.out.println(">>> REGISTRAR PARTIDA (SÚMULA) <<<");
        renderizarTabelaCampeonatos();
        System.out.println();
        renderizarTabelaEquipes();
        System.out.println("--------------------------------------------------");

        System.out.print("Nome do Campeonato: ");
        ObjectId idCamp = buscarIdCampeonatoPorNome(scanner.nextLine().trim());
        System.out.print("TAG da Equipe A: ");
        ObjectId idA = buscarIdEquipePorTag(scanner.nextLine().trim());
        System.out.print("TAG da Equipe B: ");
        ObjectId idB = buscarIdEquipePorTag(scanner.nextLine().trim());

        if (idCamp == null || idA == null || idB == null) {
            System.out.println("\nErro: Campeonato ou Equipes não encontrados! Verifique a ortografia.");
            pausarParaContinuar();
            return;
        }
        if (idA.equals(idB)) {
            System.out.println("\nERRO: Uma equipe não pode jogar contra si mesma!");
            pausarParaContinuar();
            return;
        }
        if (!verificarInscricao(idCamp, idA)) {
            System.out.println("\nERRO: A Equipe A não está devidamente inscrita neste campeonato!");
            pausarParaContinuar();
            return;
        }
        if (!verificarInscricao(idCamp, idB)) {
            System.out.println("\nERRO: A Equipe B não está devidamente inscrita neste campeonato!");
            pausarParaContinuar();
            return;
        }

        try {
            System.out.print("Placar da Equipe A: ");
            int placarA = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Placar da Equipe B: ");
            int placarB = Integer.parseInt(scanner.nextLine().trim());

            if (placarA < 0 || placarB < 0) {
                System.out.println("\nERRO: O placar não pode ser um número negativo!");
                pausarParaContinuar();
                return;
            }

            Document partida = new Document("id_campeonato", idCamp)
                    .append("equipe_a", new Document("id_equipe", idA).append("placar", placarA))
                    .append("equipe_b", new Document("id_equipe", idB).append("placar", placarB));

            colPartidas.insertOne(partida);
            System.out.println("\n✓ Súmula da partida registrada e validada com sucesso!");
        } catch (NumberFormatException e) {
            System.out.println("\nErro: Você deve digitar apenas números inteiros para o placar.");
        }
        pausarParaContinuar();
    }

    private static void registrarResultadoPremicao() {
        limparTela();
        System.out.println(">>> REGISTRAR RESULTADO DO TORNEIO (PREMIAÇÃO) <<<");
        renderizarTabelaCampeonatos();
        System.out.println();
        renderizarTabelaEquipes();
        System.out.println("--------------------------------------------------");

        System.out.print("Nome do Campeonato: ");
        ObjectId idCamp = buscarIdCampeonatoPorNome(scanner.nextLine().trim());
        System.out.print("TAG da Equipe: ");
        ObjectId idEquipe = buscarIdEquipePorTag(scanner.nextLine().trim());

        if (idCamp == null || idEquipe == null) {
            System.out.println("\nErro: Campeonato ou Equipe não encontrados!");
            pausarParaContinuar();
            return;
        }

        Document camp = colCampeonatos.find(Filters.eq("_id", idCamp)).first();
        if (camp == null) {
            System.out.println("\nErro: Campeonato não encontrado!");
            pausarParaContinuar();
            return;
        }

        List<Document> inscricoes = camp.getList("inscricoes", Document.class);
        if (inscricoes == null) inscricoes = new ArrayList<>();

        boolean estaInscrita = false;
        for (Document insc : inscricoes) {
            if (idEquipe.equals(insc.getObjectId("id_equipe"))) {
                estaInscrita = true;
                break;
            }
        }

        if (!estaInscrita) {
            System.out.println("\nERRO: Esta equipe não está inscrita neste campeonato.");
            pausarParaContinuar();
            return;
        }

        double tetoPremiacao = toDouble(camp.get("premiacao"));

        try {
            System.out.print("Colocação final (ex: 1 para Campeão, 2 para Vice): ");
            int colocacao = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Premiação Faturada pela Equipe (R$): ");
            double premio = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

            if (colocacao <= 0 || premio < 0) {
                System.out.println("\nERRO: A colocação deve ser maior que zero e a premiação não pode ser negativa!");
                pausarParaContinuar();
                return;
            }

            double totalJaDistribuido = 0.0;
            for (Document insc : inscricoes) {
                ObjectId outraEquipeId = insc.getObjectId("id_equipe");
                if (!idEquipe.equals(outraEquipeId)) {
                    if (toInt(insc.get("colocacao")) == colocacao) {
                        Document eq = colEquipes.find(Filters.eq("_id", outraEquipeId)).first();
                        String tagOcupante = eq != null ? eq.getString("tag") : "DESCONHECIDA";
                        System.out.println("\nERRO: A equipe [" + tagOcupante + "] já está registrada no " + colocacao + "º lugar deste torneio!");
                        pausarParaContinuar();
                        return;
                    }
                    totalJaDistribuido += toDouble(insc.get("premiacao_recebida"));
                }
            }

            if ((totalJaDistribuido + premio) > tetoPremiacao) {
                double saldoRestante = tetoPremiacao - totalJaDistribuido;
                System.out.printf("\nERRO: Orçamento estourado! O torneio tem um teto de R$ %.2f.%n", tetoPremiacao);
                System.out.printf("Já foram distribuídos R$ %.2f para outras equipes.%n", totalJaDistribuido);
                System.out.printf("Saldo restante disponível para premiação: R$ %.2f.%n", saldoRestante);
                pausarParaContinuar();
                return;
            }

            colCampeonatos.updateOne(
                    Filters.and(
                            Filters.eq("_id", idCamp),
                            Filters.eq("inscricoes.id_equipe", idEquipe)
                    ),
                    Updates.combine(
                            Updates.set("inscricoes.$.colocacao", colocacao),
                            Updates.set("inscricoes.$.premiacao_recebida", premio)
                    )
            );
            System.out.println("\n✓ Resultado salvo na ficha da equipe com sucesso!");
        } catch (NumberFormatException e) {
            System.out.println("\nErro: Você digitou formatos de números inválidos.");
        }
        pausarParaContinuar();
    }

    // ==================== RELATÓRIOS ====================

    private static void relatorioEquipesInscritas() {
        limparTela();
        System.out.println("--- RELATÓRIO 1: EQUIPES INSCRITAS POR TORNEIO ---");

        List<Bson> pipeline = Arrays.asList(
                Aggregates.unwind("$inscricoes"),
                Aggregates.lookup("equipes", "inscricoes.id_equipe", "_id", "equipe"),
                Aggregates.unwind("$equipe"),
                Aggregates.sort(Sorts.orderBy(Sorts.ascending("nome"), Sorts.ascending("equipe.nome"))),
                Aggregates.project(Projections.fields(
                        Projections.computed("camp", "$nome"),
                        Projections.computed("time", "$equipe.nome"),
                        Projections.computed("tag", "$equipe.tag")
                ))
        );

        String ultimo = "";
        boolean encontrou = false;
        for (Document doc : colCampeonatos.aggregate(pipeline)) {
            encontrou = true;
            String camp = doc.getString("camp");
            if (!camp.equals(ultimo)) {
                System.out.println("\n• " + camp);
                ultimo = camp;
            }
            System.out.printf("   - %s [%s]%n", doc.getString("time"), doc.getString("tag"));
        }
        if (!encontrou) System.out.println("\nNenhuma equipe inscrita nos campeonatos.");
        pausarParaContinuar();
    }

    private static void relatorioFinanceiroParticipacao() {
        limparTela();
        System.out.println("--- RELATÓRIO 2: FINANCEIRO DE EQUIPES (FATURAMENTO) ---");

        List<Bson> pipeline = Arrays.asList(
                Aggregates.unwind("$inscricoes"),
                Aggregates.group(
                        "$inscricoes.id_equipe",
                        Accumulators.sum("torneios", 1),
                        Accumulators.sum("total_faturado", "$inscricoes.premiacao_recebida")
                ),
                Aggregates.lookup("equipes", "_id", "_id", "equipe"),
                Aggregates.unwind("$equipe"),
                Aggregates.sort(Sorts.orderBy(Sorts.descending("total_faturado"), Sorts.descending("torneios"))),
                Aggregates.project(Projections.fields(
                        Projections.computed("nome", "$equipe.nome"),
                        Projections.computed("tag", "$equipe.tag"),
                        Projections.include("torneios", "total_faturado")
                ))
        );

        boolean encontrou = false;
        System.out.printf("%-22s | %-8s | %-8s | %s%n", "EQUIPE", "TAG", "TORNEIOS", "TOTAL FATURADO (R$)");
        System.out.println("-----------------------+----------+----------+------------------------");
        for (Document doc : colCampeonatos.aggregate(pipeline)) {
            encontrou = true;
            System.out.printf("%-22s | %-8s | %-8d | R$ %,14.2f%n",
                    doc.getString("nome"),
                    "[" + doc.getString("tag") + "]",
                    toInt(doc.get("torneios")),
                    toDouble(doc.get("total_faturado")));
        }
        if (!encontrou) System.out.println("\nNenhum dado financeiro encontrado.");
        pausarParaContinuar();
    }

    private static void relatorioHistoricoCampeonatos() {
        limparTela();
        System.out.println("--- RELATÓRIO 3: HISTÓRICO E RESULTADO DOS CAMPEONATOS ---");

        Document ordemColocacao = new Document("$cond", Arrays.asList(
                new Document("$eq", Arrays.asList("$inscricoes.colocacao", 0)),
                999,
                "$inscricoes.colocacao"
        ));

        List<Bson> pipeline = Arrays.asList(
                Aggregates.unwind("$inscricoes"),
                Aggregates.lookup("equipes", "inscricoes.id_equipe", "_id", "equipe"),
                Aggregates.unwind("$equipe"),
                new Document("$addFields", new Document("ordem_colocacao", ordemColocacao)),
                Aggregates.sort(Sorts.orderBy(
                        Sorts.ascending("nome"),
                        Sorts.ascending("ordem_colocacao"),
                        Sorts.ascending("equipe.nome")
                )),
                Aggregates.project(Projections.fields(
                        Projections.computed("camp", "$nome"),
                        Projections.include("premiacao"),
                        Projections.computed("time", "$equipe.nome"),
                        Projections.computed("tag", "$equipe.tag"),
                        Projections.computed("colocacao", "$inscricoes.colocacao"),
                        Projections.computed("premiacao_recebida", "$inscricoes.premiacao_recebida")
                ))
        );

        String ultimoTorneio = "";
        boolean encontrou = false;
        for (Document doc : colCampeonatos.aggregate(pipeline)) {
            encontrou = true;
            String torneio = doc.getString("camp");
            if (!torneio.equals(ultimoTorneio)) {
                System.out.printf("%n🏆 CAMPEONATO: %s (Total: R$ %,.2f)%n", torneio, toDouble(doc.get("premiacao")));
                System.out.printf("   %-5s | %-20s | %s%n", "POS.", "EQUIPE", "PRÊMIO GANHO");
                System.out.println("   ------+----------------------+----------------");
                ultimoTorneio = torneio;
            }

            int col = toInt(doc.get("colocacao"));
            String posicao = col == 0 ? "-" : col + "º";
            System.out.printf("   %-5s | %-20s | R$ %,.2f%n",
                    posicao,
                    doc.getString("time") + " [" + doc.getString("tag") + "]",
                    toDouble(doc.get("premiacao_recebida")));
        }
        if (!encontrou) System.out.println("\nNenhum dado de campeonato encontrado.");
        pausarParaContinuar();
    }

    private static void relatorioTabelaCampeonato() {
        limparTela();
        System.out.println("--- RELATÓRIO 4: TABELA DE CLASSIFICAÇÃO DO CAMPEONATO ---");
        renderizarTabelaCampeonatos();
        System.out.println("--------------------------------------------------");
        System.out.print("Digite o NOME do Campeonato: ");
        ObjectId idCamp = buscarIdCampeonatoPorNome(scanner.nextLine().trim());

        if (idCamp == null) {
            System.out.println("\nCampeonato não encontrado.");
            pausarParaContinuar();
            return;
        }

        Document camp = colCampeonatos.find(Filters.eq("_id", idCamp)).first();
        List<Document> inscricoes = camp != null ? camp.getList("inscricoes", Document.class) : null;

        if (inscricoes == null || inscricoes.isEmpty()) {
            System.out.println("\nNão há equipes inscritas neste campeonato.");
            pausarParaContinuar();
            return;
        }

        List<ObjectId> idsEquipes = new ArrayList<>();
        for (Document insc : inscricoes) {
            ObjectId idEq = insc.getObjectId("id_equipe");
            if (idEq != null) idsEquipes.add(idEq);
        }

        Map<ObjectId, LinhaTabela> tabela = new HashMap<>();
        for (Document eq : colEquipes.find(Filters.in("_id", idsEquipes))) {
            tabela.put(eq.getObjectId("_id"), new LinhaTabela(eq.getString("nome"), eq.getString("tag")));
        }

        if (tabela.isEmpty()) {
            System.out.println("\nNão há equipes cadastradas para este campeonato.");
            pausarParaContinuar();
            return;
        }

        for (Document partida : colPartidas.find(Filters.eq("id_campeonato", idCamp))) {
            Document eqA = partida.get("equipe_a", Document.class);
            Document eqB = partida.get("equipe_b", Document.class);
            if (eqA == null || eqB == null) continue;

            LinhaTabela linhaA = tabela.get(eqA.getObjectId("id_equipe"));
            LinhaTabela linhaB = tabela.get(eqB.getObjectId("id_equipe"));
            if (linhaA == null || linhaB == null) continue;

            int placarA = toInt(eqA.get("placar"));
            int placarB = toInt(eqB.get("placar"));

            linhaA.jogos++;
            linhaB.jogos++;
            linhaA.saldo += (placarA - placarB);
            linhaB.saldo += (placarB - placarA);

            if (placarA > placarB) {
                linhaA.vitorias++;
                linhaA.pontos += 3;
                linhaB.derrotas++;
            } else if (placarB > placarA) {
                linhaB.vitorias++;
                linhaB.pontos += 3;
                linhaA.derrotas++;
            } else {
                linhaA.empates++;
                linhaA.pontos += 1;
                linhaB.empates++;
                linhaB.pontos += 1;
            }
        }

        List<LinhaTabela> classificacao = new ArrayList<>(tabela.values());
        classificacao.sort((a, b) -> {
            int cmp = Integer.compare(b.pontos, a.pontos);
            if (cmp != 0) return cmp;
            cmp = Integer.compare(b.vitorias, a.vitorias);
            if (cmp != 0) return cmp;
            cmp = Integer.compare(b.saldo, a.saldo);
            if (cmp != 0) return cmp;
            return a.nome.compareToIgnoreCase(b.nome);
        });

        System.out.printf("%n🏆 TABELA DE CLASSIFICAÇÃO: %s%n", camp.getString("nome"));
        System.out.printf("%-4s | %-28s | %3s | %2s | %2s | %2s | %2s | %5s%n",
                "POS.", "EQUIPE", "PTS", "J", "V", "E", "D", "SALDO");
        System.out.println("-----+------------------------------+-----+----+----+----+----+------");

        int pos = 1;
        for (LinhaTabela l : classificacao) {
            String equipeLabel = l.nome + " [" + l.tag + "]";
            System.out.printf("%-4s | %-28s | %3d | %2d | %2d | %2d | %2d | %5d%n",
                    pos + "º", equipeLabel, l.pontos, l.jogos, l.vitorias, l.empates, l.derrotas, l.saldo);
            pos++;
        }

        pausarParaContinuar();
    }

    private static class LinhaTabela {
        String nome;
        String tag;
        int pontos;
        int jogos;
        int vitorias;
        int empates;
        int derrotas;
        int saldo;

        LinhaTabela(String nome, String tag) {
            this.nome = nome;
            this.tag = tag;
        }
    }
}