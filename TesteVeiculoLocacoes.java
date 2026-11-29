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
import java.util.List;

public class TesteVeiculoLocacoes {

    private static final StringBuilder relatorio = new StringBuilder();
    private static final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final VeiculoDAO veiculoDAO = new VeiculoDAO();

    private static final String CNH = "TST-CNH-VL";
    private static final String CARRO_A = "TST-V01";   // Carro com 3 locações
    private static final String MOTO_B = "TST-V02";    // Moto com 1 locação
    private static final String CARRO_C = "TST-V03";   // Carro que nunca foi alugado
    private static final String NAO_EXISTE = "TST-NAO-EXISTE";
    private static final List<String> PLACAS = List.of(CARRO_A, MOTO_B, CARRO_C);

    private static void verificar(String descricao, boolean passou) {
        relatorio.append(passou ? "OK       " : "FALHOU   ")
                .append(descricao)
                .append("\n");
    }

    private static LocalDate d(String data) {
        return LocalDate.parse(data);   // "2026-12-10"
    }

    private static Locacao alugar(Veiculo veiculo, Cliente cliente, String inicio, String fim,
                                  boolean ativa) throws SQLException {
        Locacao locacao = new Locacao(d(inicio), d(fim), veiculo, cliente, ativa);
        locacao.setMetodoPag("PIX");
        locacao.setPreco(100.0);
        locacaoDAO.inserir(locacao);
        return locacao;
    }

    private static ArrayList<Integer> ids(ArrayList<Locacao> locacoes) {
        ArrayList<Integer> resultado = new ArrayList<>();
        for (Locacao l : locacoes) {
            resultado.add(l.getId());
        }
        return resultado;
    }

    // Confere os conflitos de um veículo numa janela: mesmos ids, e NA MESMA ORDEM (por data de início)
    private static void verificarConflitos(String descricao, String placa, String inicio, String fim,
                                           List<Integer> esperados) throws SQLException {
        ArrayList<Integer> encontrados = ids(locacaoDAO.conflitos(placa, d(inicio), d(fim)));
        verificar(descricao, encontrados.equals(esperados));
    }

    private static void limpar() throws SQLException {
        for (Locacao l : locacaoDAO.listarLocacoes()) {
            if (CNH.equals(l.getCliente().getCnh()) || PLACAS.contains(l.getVeiculo().getPlaca())) {
                locacaoDAO.deletar(l.getId());
            }
        }
        clienteDAO.deletar(CNH);
        for (String placa : PLACAS) {
            veiculoDAO.deletar(placa);
        }
    }

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
            limpar();   // sobra de uma execução anterior

            // ---------- Preparação ----------
            Cliente cliente = new Cliente(CNH, "Diego Teste", LocalDate.of(1990, 5, 15));
            clienteDAO.inserir(cliente);

            Veiculo carroA = new Carro(120.0, CARRO_A, "Fiat", "2020", "SP", "Uno", "Branco", "1.0", "t", "Popular", 5);
            Veiculo motoB = new Moto(80.0, MOTO_B, "Honda", "2021", "SP", "CG 160", "Preta", "160cc", "t", "Urbana");
            Veiculo carroC = new Carro(140.0, CARRO_C, "Toyota", "2023", "RJ", "Etios", "Prata", "1.5", "t", "Sedan", 5);
            veiculoDAO.inserir(carroA);
            veiculoDAO.inserir(motoB);
            veiculoDAO.inserir(carroC);

            // O carro A recebe 3 locações gravadas FORA de ordem de propósito
            Locacao r1 = alugar(carroA, cliente, "2026-12-20", "2026-12-25", false);  // a última no calendário
            Locacao r2 = alugar(carroA, cliente, "2026-11-01", "2026-11-05", false);  // a primeira no calendário
            Locacao r3 = alugar(carroA, cliente, "2026-12-01", "2026-12-10", true);   // a do meio
            Locacao rMoto = alugar(motoB, cliente, "2026-12-12", "2026-12-14", false);
            // carroC: nenhuma locação

            // ---------- locacoesDoVeiculo ----------
            ArrayList<Locacao> doCarroA = locacaoDAO.locacoesDoVeiculo(CARRO_A);
            verificar("carro A tem 3 locações", doCarroA.size() == 3);
            verificar("vêm em ordem de data de início, não na ordem em que foram gravadas",
                    ids(doCarroA).equals(List.of(r2.getId(), r3.getId(), r1.getId())));

            boolean todasDoCarroA = true;
            for (Locacao l : doCarroA) {
                if (!CARRO_A.equals(l.getVeiculo().getPlaca())) {
                    todasDoCarroA = false;
                }
            }
            verificar("só aparecem locações do carro A (não vaza a locação da moto)", todasDoCarroA);

            if (doCarroA.size() == 3) {
                Locacao primeira = doCarroA.get(0);   // a de novembro
                verificar("locação reconstruída: datas, preço e pagamento",
                        d("2026-11-01").equals(primeira.getDataInicio())
                                && d("2026-11-05").equals(primeira.getDataFinal())
                                && Math.abs(primeira.getPreco() - 100.0) < 0.001
                                && "PIX".equals(primeira.getMetodoPag()));
                verificar("locação reconstruída: cliente e veículo (Carro)",
                        CNH.equals(primeira.getCliente().getCnh())
                                && primeira.getVeiculo() instanceof Carro);
                verificar("ativa é lida de cada locação (a do meio é a única ativa)",
                        !doCarroA.get(0).isAtiva() && doCarroA.get(1).isAtiva() && !doCarroA.get(2).isAtiva());
            }

            ArrayList<Locacao> daMoto = locacaoDAO.locacoesDoVeiculo(MOTO_B);
            verificar("moto B tem exatamente 1 locação e o veículo volta como Moto",
                    daMoto.size() == 1 && daMoto.get(0).getVeiculo() instanceof Moto
                            && daMoto.get(0).getId() == rMoto.getId());

            verificar("veículo que nunca foi alugado devolve lista vazia (não null)",
                    locacaoDAO.locacoesDoVeiculo(CARRO_C) != null
                            && locacaoDAO.locacoesDoVeiculo(CARRO_C).isEmpty());
            verificar("placa inexistente devolve lista vazia (não null)",
                    locacaoDAO.locacoesDoVeiculo(NAO_EXISTE) != null
                            && locacaoDAO.locacoesDoVeiculo(NAO_EXISTE).isEmpty());

            // ---------- conflitos (carro A: nov 01-05, dez 01-10, dez 20-25) ----------
            verificarConflitos("janela dentro de uma locação (05/12 a 08/12) devolve essa locação",
                    CARRO_A, "2026-12-05", "2026-12-08", List.of(r3.getId()));
            verificarConflitos("janela que toca duas locações devolve as duas, em ordem (08/12 a 22/12)",
                    CARRO_A, "2026-12-08", "2026-12-22", List.of(r3.getId(), r1.getId()));
            verificarConflitos("janela no intervalo entre locações não tem conflito (11/12 a 19/12)",
                    CARRO_A, "2026-12-11", "2026-12-19", List.of());
            verificarConflitos("janela de um dia no último dia de uma locação conflita (10/12)",
                    CARRO_A, "2026-12-10", "2026-12-10", List.of(r3.getId()));
            verificarConflitos("janela de um dia no primeiro dia de uma locação conflita (20/12)",
                    CARRO_A, "2026-12-20", "2026-12-20", List.of(r1.getId()));
            verificarConflitos("janela no último dia da última locação conflita (25/12)",
                    CARRO_A, "2026-12-25", "2026-12-25", List.of(r1.getId()));
            verificarConflitos("janela no dia seguinte ao fim da última locação não conflita (26/12 a 30/12)",
                    CARRO_A, "2026-12-26", "2026-12-30", List.of());
            verificarConflitos("janela no dia seguinte ao fim de uma locação não conflita (06/11 a 30/11)",
                    CARRO_A, "2026-11-06", "2026-11-30", List.of());
            verificarConflitos("janela que cobre todas as locações devolve as três, em ordem",
                    CARRO_A, "2026-01-01", "2026-12-31", List.of(r2.getId(), r3.getId(), r1.getId()));
            verificarConflitos("janela antes de todas as locações não conflita (outubro)",
                    CARRO_A, "2026-10-01", "2026-10-31", List.of());
            verificarConflitos("locação de OUTRO veículo nas mesmas datas não conflita (12/12 a 14/12)",
                    CARRO_A, "2026-12-12", "2026-12-14", List.of());
            verificarConflitos("a moto conflita nas suas próprias datas (12/12 a 14/12)",
                    MOTO_B, "2026-12-12", "2026-12-14", List.of(rMoto.getId()));
            verificarConflitos("veículo que nunca foi alugado nunca tem conflito",
                    CARRO_C, "2026-01-01", "2027-12-31", List.of());
            verificarConflitos("placa inexistente não tem conflitos",
                    NAO_EXISTE, "2026-01-01", "2027-12-31", List.of());

            // ---------- veiculoDisponivel ----------
            verificar("carro A está livre no intervalo entre locações (11/12 a 19/12)",
                    locacaoDAO.veiculoDisponivel(CARRO_A, d("2026-12-11"), d("2026-12-19")));
            verificar("carro A está ocupado dentro de uma locação (05/12 a 08/12)",
                    !locacaoDAO.veiculoDisponivel(CARRO_A, d("2026-12-05"), d("2026-12-08")));
            verificar("carro A está ocupado no último dia de uma locação (10/12)",
                    !locacaoDAO.veiculoDisponivel(CARRO_A, d("2026-12-10"), d("2026-12-10")));
            verificar("carro A está livre depois da última locação (26/12 a 30/12)",
                    locacaoDAO.veiculoDisponivel(CARRO_A, d("2026-12-26"), d("2026-12-30")));
            verificar("locação NÃO ativa também ocupa o veículo (a de 20/12 não é ativa)",
                    !locacaoDAO.veiculoDisponivel(CARRO_A, d("2026-12-21"), d("2026-12-22")));
            verificar("carro C, que nunca foi alugado, está livre o ano inteiro",
                    locacaoDAO.veiculoDisponivel(CARRO_C, d("2026-01-01"), d("2026-12-31")));
            verificar("moto B está ocupada nas suas datas (12/12 a 14/12)",
                    !locacaoDAO.veiculoDisponivel(MOTO_B, d("2026-12-12"), d("2026-12-14")));
            verificar("moto B está livre depois da locação (15/12 a 16/12)",
                    locacaoDAO.veiculoDisponivel(MOTO_B, d("2026-12-15"), d("2026-12-16")));
            verificar("placa inexistente devolve true (por isso o Controle deve checar se o veículo existe antes)",
                    locacaoDAO.veiculoDisponivel(NAO_EXISTE, d("2026-12-01"), d("2026-12-05")));

            // Marcar como não ativa não muda nada na disponibilidade
            locacaoDAO.atualizaAtiva(r3.getId(), false);
            verificar("mudar o campo ativa não altera a disponibilidade",
                    !locacaoDAO.veiculoDisponivel(CARRO_A, d("2026-12-05"), d("2026-12-08")));

            // ---------- As duas formas de perguntar concordam ----------
            String[][] janelas = {
                    {"2026-12-05", "2026-12-08"}, {"2026-12-11", "2026-12-19"}, {"2026-12-10", "2026-12-10"},
                    {"2026-12-26", "2026-12-30"}, {"2026-01-01", "2026-12-31"}, {"2026-10-01", "2026-10-31"},
                    {"2026-12-12", "2026-12-14"}, {"2026-12-15", "2026-12-16"}
            };
            boolean concordam = true;
            for (String[] janela : janelas) {
                LocalDate ini = d(janela[0]);
                LocalDate fim = d(janela[1]);
                for (String placa : PLACAS) {
                    boolean porLocacoes = locacaoDAO.veiculoDisponivel(placa, ini, fim);
                    boolean porVeiculos = false;
                    for (Veiculo v : veiculoDAO.disponiveis(ini, fim)) {
                        if (v.getPlaca().equals(placa)) {
                            porVeiculos = true;
                        }
                    }
                    if (porLocacoes != porVeiculos) {
                        concordam = false;
                    }
                }
            }
            verificar("veiculoDisponivel e VeiculoDAO.disponiveis dão a mesma resposta em 8 janelas x 3 veículos",
                    concordam);

            // ---------- Apagar libera ----------
            verificar("deletar a locação de 01/12 a 10/12 devolve true", locacaoDAO.deletar(r3.getId()));
            verificar("depois de apagar, o carro A fica livre naquele período (05/12 a 08/12)",
                    locacaoDAO.veiculoDisponivel(CARRO_A, d("2026-12-05"), d("2026-12-08")));
            verificar("e a lista do carro A agora tem 2 locações, em ordem",
                    ids(locacaoDAO.locacoesDoVeiculo(CARRO_A)).equals(List.of(r2.getId(), r1.getId())));

            limpar();   // não deixa lixo no banco
            Aviso.informacao(relatorio.toString());

        } catch (SQLException e) {
            Aviso.erro("Erro inesperado: " + e.getMessage() + "\n\nResultado até aqui:\n" + relatorio);
        }
    }
}