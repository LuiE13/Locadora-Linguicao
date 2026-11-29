import DAO.ClienteDAO;
import DAO.Conexao;
import DAO.LocacaoDAO;
import DAO.VeiculoDAO;
import Modelo.Carro;
import Modelo.Cliente;
import Modelo.Locacao;
import Modelo.Moto;
import Modelo.Veiculo;
import Vizualizacao.Aviso;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class TesteLocacao {

    private static final StringBuilder relatorio = new StringBuilder();
    private static final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final VeiculoDAO veiculoDAO = new VeiculoDAO();

    // Dados usados só neste teste
    private static final String CNH = "TST-CNH-LOC";
    private static final String PLACA_CARRO = "TST-L001";
    private static final String PLACA_MOTO = "TST-L002";

    // Uma operação do banco que pode lançar SQLException (usada nas lambdas abaixo)
    private interface Operacao {
        void executar() throws SQLException;
    }

    // Devolve true se a operação foi REJEITADA com SQLException
    private static boolean foiRejeitada(Operacao operacao) {
        try {
            operacao.executar();
            return false;
        } catch (SQLException e) {
            return true;
        }
    }

    private static void verificar(String descricao, boolean passou) {
        relatorio.append(passou ? "OK       " : "FALHOU   ")
                .append(descricao)
                .append("\n");
    }

    private static Locacao novaLocacao(LocalDate inicio, LocalDate fim, Veiculo veiculo,
                                       Cliente cliente, String metodoPag, double preco) {
        Locacao locacao = new Locacao(inicio, fim, veiculo, cliente, true);
        locacao.setMetodoPag(metodoPag);
        locacao.setPreco(preco);
        return locacao;
    }

    // Apaga tudo que o teste criou (locações primeiro, por causa das chaves estrangeiras)
    private static void limpar() throws SQLException {
        for (Locacao l : locacaoDAO.listarLocacoes()) {
            boolean doTeste = CNH.equals(l.getCliente().getCnh())
                    || PLACA_CARRO.equals(l.getVeiculo().getPlaca())
                    || PLACA_MOTO.equals(l.getVeiculo().getPlaca());
            if (doTeste) {
                locacaoDAO.deletar(l.getId());
            }
        }
        clienteDAO.deletar(CNH);
        veiculoDAO.deletar(PLACA_CARRO);
        veiculoDAO.deletar(PLACA_MOTO);
    }

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
            limpar();   // sobra de uma execução anterior

            // ---------- Preparação: um cliente, um carro e uma moto ----------
            Cliente cliente = new Cliente(CNH, "Bruno Teste", LocalDate.of(1995, 3, 20));
            Veiculo carro = new Carro(120.0, PLACA_CARRO, "Fiat", "2020", "SP", "Uno", "Branco",
                    "1.0", "Carro de teste", "Popular", 5);
            Veiculo moto = new Moto(80.0, PLACA_MOTO, "Honda", "2021", "SP", "CG 160", "Preta",
                    "160cc", "Moto de teste", "Urbana");
            clienteDAO.inserir(cliente);
            veiculoDAO.inserir(carro);
            veiculoDAO.inserir(moto);

            // ---------- Inserir ----------
            Locacao locCarro = novaLocacao(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5),
                    carro, cliente, "PIX", 480.0);
            Locacao locMoto = novaLocacao(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12),
                    moto, cliente, "CREDITO", 160.0);

            verificar("novo objeto ainda não tem id (0)", locCarro.getId() == 0);
            locacaoDAO.inserir(locCarro);
            locacaoDAO.inserir(locMoto);
            verificar("inserir preenche o id gerado no objeto", locCarro.getId() > 0);
            verificar("duas locações recebem ids diferentes", locCarro.getId() != locMoto.getId());

            // ---------- Ler ----------
            Locacao lida = locacaoDAO.lerLocacao(locCarro.getId());
            verificar("lerLocacao encontra a locação inserida", lida != null);
            if (lida != null) {
                verificar("id lido confere", lida.getId() == locCarro.getId());
                verificar("dataInicio salva e lida como LocalDate",
                        LocalDate.of(2026, 12, 1).equals(lida.getDataInicio()));
                verificar("dataFinal salva e lida como LocalDate",
                        LocalDate.of(2026, 12, 5).equals(lida.getDataFinal()));
                verificar("ativa lida como true", lida.isAtiva());
                verificar("preco lido (480.0)", Math.abs(lida.getPreco() - 480.0) < 0.001);
                verificar("metodoPag lido (PIX)", "PIX".equals(lida.getMetodoPag()));
                verificar("cliente reconstruído (cnh e nome)",
                        lida.getCliente() != null
                                && CNH.equals(lida.getCliente().getCnh())
                                && "Bruno Teste".equals(lida.getCliente().getNome()));
                verificar("veículo da locação volta como Carro",
                        lida.getVeiculo() instanceof Carro
                                && PLACA_CARRO.equals(lida.getVeiculo().getPlaca()));
            }

            Locacao lidaMoto = locacaoDAO.lerLocacao(locMoto.getId());
            verificar("veículo da outra locação volta como Moto",
                    lidaMoto != null && lidaMoto.getVeiculo() instanceof Moto);
            verificar("metodoPag da outra locação (CREDITO)",
                    lidaMoto != null && "CREDITO".equals(lidaMoto.getMetodoPag()));

            verificar("lerLocacao de id inexistente devolve null", locacaoDAO.lerLocacao(999999) == null);

            // ---------- Listar ----------
            ArrayList<Integer> idsListados = new ArrayList<>();
            for (Locacao l : locacaoDAO.listarLocacoes()) {
                idsListados.add(l.getId());
            }
            verificar("listarLocacoes contém as duas locações de teste",
                    idsListados.contains(locCarro.getId()) && idsListados.contains(locMoto.getId()));

            // ---------- Atualizar ativa ----------
            verificar("atualizaAtiva(false) devolve true",
                    locacaoDAO.atualizaAtiva(locCarro.getId(), false));
            Locacao encerrada = locacaoDAO.lerLocacao(locCarro.getId());
            verificar("locação aparece como não ativa depois de encerrada",
                    encerrada != null && !encerrada.isAtiva());
            verificar("a outra locação continua ativa",
                    locacaoDAO.lerLocacao(locMoto.getId()).isAtiva());
            locacaoDAO.atualizaAtiva(locCarro.getId(), true);
            verificar("atualizaAtiva(true) reativa a locação",
                    locacaoDAO.lerLocacao(locCarro.getId()).isAtiva());
            verificar("atualizaAtiva de id inexistente devolve false",
                    !locacaoDAO.atualizaAtiva(999999, false));

            // ---------- Regras do banco (chaves estrangeiras e CHECK) ----------
            Cliente fantasma = new Cliente("NAO-EXISTE", "Fantasma", LocalDate.of(1990, 1, 1));
            verificar("locação com cliente inexistente é rejeitada (chave estrangeira)",
                    foiRejeitada(() -> locacaoDAO.inserir(novaLocacao(
                            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22),
                            carro, fantasma, "PIX", 100.0))));

            Veiculo placaFantasma = new Moto(50.0, "NAO-EXISTE", "X", "2000", "SP", "X", "Azul",
                    "100cc", "d", "Urbana");
            verificar("locação com veículo inexistente é rejeitada (chave estrangeira)",
                    foiRejeitada(() -> locacaoDAO.inserir(novaLocacao(
                            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22),
                            placaFantasma, cliente, "PIX", 100.0))));

            verificar("metodoPag inválido (DINHEIRO) é rejeitado (CHECK)",
                    foiRejeitada(() -> locacaoDAO.inserir(novaLocacao(
                            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22),
                            carro, cliente, "DINHEIRO", 100.0))));

            verificar("metodoPag vazio (null) é rejeitado (NOT NULL)",
                    foiRejeitada(() -> locacaoDAO.inserir(novaLocacao(
                            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22),
                            carro, cliente, null, 100.0))));

            verificar("não dá para deletar cliente que tem locação",
                    foiRejeitada(() -> clienteDAO.deletar(CNH)));
            verificar("não dá para deletar veículo que tem locação",
                    foiRejeitada(() -> veiculoDAO.deletar(PLACA_CARRO)));
            verificar("o cliente continua no banco depois da tentativa", clienteDAO.lerCliente(CNH) != null);

            // ---------- Deletar ----------
            verificar("deletar locação existente devolve true", locacaoDAO.deletar(locCarro.getId()));
            verificar("deletar locação inexistente devolve false", !locacaoDAO.deletar(locCarro.getId()));
            verificar("lerLocacao devolve null depois de deletar",
                    locacaoDAO.lerLocacao(locCarro.getId()) == null);

            locacaoDAO.deletar(locMoto.getId());
            verificar("sem locações, o cliente pode ser deletado", clienteDAO.deletar(CNH));
            verificar("sem locações, o veículo pode ser deletado", veiculoDAO.deletar(PLACA_CARRO));

            limpar();   // não deixa lixo no banco
            Aviso.informacao(relatorio.toString());

        } catch (SQLException e) {
            Aviso.erro("Erro inesperado: " + e.getMessage() + "\n\nResultado até aqui:\n" + relatorio);
        }
    }
}