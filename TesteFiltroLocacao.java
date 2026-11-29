import DAO.ClienteDAO;
import DAO.Conexao;
import DAO.LocacaoDAO;
import DAO.VeiculoDAO;
import Modelo.Carro;
import Modelo.Cliente;
import Modelo.FiltroLocacao;
import Modelo.Locacao;
import Modelo.Moto;
import Modelo.Veiculo;
import Vizualizacao.Aviso;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TesteFiltroLocacao {

    private static final StringBuilder relatorio = new StringBuilder();
    private static final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final VeiculoDAO veiculoDAO = new VeiculoDAO();

    private static final String CNH = "TST-CNH-FL";
    private static final String CARRO = "TST-F01";
    private static final String MOTO = "TST-F02";
    private static final List<String> PLACAS = List.of(CARRO, MOTO);

    private static void verificar(String descricao, boolean passou) {
        relatorio.append(passou ? "OK       " : "FALHOU   ")
                .append(descricao)
                .append("\n");
    }

    private static boolean igual(double a, double b) {
        return Math.abs(a - b) < 0.005;   // dinheiro: compara com tolerância de meio centavo
    }

    private static FiltroLocacao filtroPor(String metodoPag) {
        FiltroLocacao filtro = new FiltroLocacao();
        filtro.setMetodoPag(metodoPag);
        return filtro;
    }

    private static Locacao alugar(Veiculo veiculo, Cliente cliente, String inicio, String fim,
                                  String metodoPag, double preco) throws SQLException {
        Locacao locacao = new Locacao(LocalDate.parse(inicio), LocalDate.parse(fim), veiculo, cliente, false);
        locacao.setMetodoPag(metodoPag);
        locacao.setPreco(preco);
        locacaoDAO.inserir(locacao);
        return locacao;
    }

    private static ArrayList<Integer> idsDe(FiltroLocacao filtro) throws SQLException {
        ArrayList<Integer> ids = new ArrayList<>();
        for (Locacao l : locacaoDAO.buscar(filtro)) {
            ids.add(l.getId());
        }
        return ids;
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

            // O banco pode já ter locações reais (dados da apresentação): anota as somas ANTES
            double antesPix = locacaoDAO.somaPrecos(filtroPor("PIX"));
            double antesCredito = locacaoDAO.somaPrecos(filtroPor("CREDITO"));
            double antesDebito = locacaoDAO.somaPrecos(filtroPor("DEBITO"));
            double antesTodas = locacaoDAO.somaPrecos();

            // ---------- Preparação ----------
            Cliente cliente = new Cliente(CNH, "Elisa Teste", LocalDate.of(1988, 9, 2));
            Veiculo carro = new Carro(120.0, CARRO, "Fiat", "2020", "SP", "Uno", "Branco", "1.0", "t", "Popular", 5);
            Veiculo moto = new Moto(80.0, MOTO, "Honda", "2021", "SP", "CG 160", "Preta", "160cc", "t", "Urbana");
            clienteDAO.inserir(cliente);
            veiculoDAO.inserir(carro);
            veiculoDAO.inserir(moto);

            Locacao l1 = alugar(carro, cliente, "2026-12-01", "2026-12-03", "PIX", 100.50);
            Locacao l2 = alugar(moto, cliente, "2026-12-05", "2026-12-07", "PIX", 200.25);
            Locacao l3 = alugar(carro, cliente, "2026-12-10", "2026-12-12", "CREDITO", 300.00);
            Locacao l4 = alugar(moto, cliente, "2026-12-15", "2026-12-16", "DEBITO", 0.10);
            Locacao l5 = alugar(carro, cliente, "2026-12-20", "2026-12-21", "DEBITO", 0.20);
            List<Integer> todasAsCinco = List.of(l1.getId(), l2.getId(), l3.getId(), l4.getId(), l5.getId());

            // ---------- buscar (filtro por metodoPag) ----------
            ArrayList<Integer> pix = idsDe(filtroPor("PIX"));
            verificar("PIX: traz as duas locações PIX", pix.contains(l1.getId()) && pix.contains(l2.getId()));
            verificar("PIX: não traz CREDITO nem DEBITO",
                    !pix.contains(l3.getId()) && !pix.contains(l4.getId()) && !pix.contains(l5.getId()));
            verificar("PIX: vêm em ordem de data de início", pix.indexOf(l1.getId()) < pix.indexOf(l2.getId()));

            boolean todasPix = true;
            for (Locacao l : locacaoDAO.buscar(filtroPor("PIX"))) {
                if (!"PIX".equals(l.getMetodoPag())) {
                    todasPix = false;
                }
            }
            verificar("PIX: nenhuma locação de outra forma de pagamento aparece (nem as reais do banco)", todasPix);

            ArrayList<Integer> credito = idsDe(filtroPor("CREDITO"));
            verificar("CREDITO: traz só a locação de crédito entre as de teste",
                    credito.contains(l3.getId()) && !credito.contains(l1.getId())
                            && !credito.contains(l2.getId()) && !credito.contains(l4.getId())
                            && !credito.contains(l5.getId()));

            ArrayList<Integer> debito = idsDe(filtroPor("DEBITO"));
            verificar("DEBITO: traz as duas de débito",
                    debito.contains(l4.getId()) && debito.contains(l5.getId()) && !debito.contains(l1.getId()));

            verificar("minúsculas funcionam (pix = PIX)", idsDe(filtroPor("pix")).equals(pix));
            verificar("espaços em volta são ignorados (' PIX ')", idsDe(filtroPor(" PIX ")).equals(pix));
            verificar("texto em branco é ignorado: traz todas as de teste", idsDe(filtroPor("   ")).containsAll(todasAsCinco));
            verificar("filtro vazio traz todas as de teste", idsDe(new FiltroLocacao()).containsAll(todasAsCinco));
            verificar("método sem nenhuma locação devolve lista vazia (não null)",
                    locacaoDAO.buscar(filtroPor("NAO_EXISTE")) != null
                            && locacaoDAO.buscar(filtroPor("NAO_EXISTE")).isEmpty());

            // ---------- somaPrecos (usa o MESMO filtro) ----------
            verificar("soma PIX aumentou 300.75 (100.50 + 200.25)",
                    igual(locacaoDAO.somaPrecos(filtroPor("PIX")) - antesPix, 300.75));
            verificar("soma CREDITO aumentou 300.00",
                    igual(locacaoDAO.somaPrecos(filtroPor("CREDITO")) - antesCredito, 300.00));
            verificar("soma DEBITO aumentou 0.30 (0.10 + 0.20)",
                    igual(locacaoDAO.somaPrecos(filtroPor("DEBITO")) - antesDebito, 0.30));
            verificar("soma sem filtro aumentou 601.05 (as cinco juntas)",
                    igual(locacaoDAO.somaPrecos() - antesTodas, 601.05));
            verificar("somaPrecos() é o mesmo que somaPrecos(filtro vazio)",
                    locacaoDAO.somaPrecos() == locacaoDAO.somaPrecos(new FiltroLocacao()));
            verificar("soma com 'pix' minúsculo é igual à soma com 'PIX'",
                    locacaoDAO.somaPrecos(filtroPor("pix")) == locacaoDAO.somaPrecos(filtroPor("PIX")));
            verificar("filtro em branco soma tudo, como o filtro vazio",
                    locacaoDAO.somaPrecos(filtroPor("   ")) == locacaoDAO.somaPrecos());
            verificar("soma de um filtro sem nenhuma locação é 0.0 (e não dá erro)",
                    locacaoDAO.somaPrecos(filtroPor("NAO_EXISTE")) == 0.0);

            double somaDebito = locacaoDAO.somaPrecos(filtroPor("DEBITO"));
            verificar("soma sai arredondada em centavos (sem 0.30000000000000004)",
                    Math.round(somaDebito * 100) / 100.0 == somaDebito);

            // buscar e somaPrecos concordam: somar à mão o que o filtro traz dá o mesmo total
            for (String metodo : List.of("PIX", "CREDITO", "DEBITO")) {
                double somaNaMao = 0;
                for (Locacao l : locacaoDAO.buscar(filtroPor(metodo))) {
                    somaNaMao += l.getPreco();
                }
                verificar("buscar e somaPrecos concordam para " + metodo,
                        igual(somaNaMao, locacaoDAO.somaPrecos(filtroPor(metodo))));
            }

            // ---------- Apagar muda o resultado ----------
            verificar("deletar a locação PIX de 200.25 devolve true", locacaoDAO.deletar(l2.getId()));
            verificar("depois de apagar, a soma PIX aumentou só 100.50",
                    igual(locacaoDAO.somaPrecos(filtroPor("PIX")) - antesPix, 100.50));
            verificar("depois de apagar, ela some da busca por PIX", !idsDe(filtroPor("PIX")).contains(l2.getId()));

            limpar();   // não deixa lixo no banco
            verificar("depois da limpeza, a soma total volta ao valor de antes",
                    igual(locacaoDAO.somaPrecos(), antesTodas));
            Aviso.informacao(relatorio.toString());

        } catch (SQLException e) {
            Aviso.erro("Erro inesperado: " + e.getMessage() + "\n\nResultado até aqui:\n" + relatorio);
        }
    }
}