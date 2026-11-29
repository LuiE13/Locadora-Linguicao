import DAO.Conexao;
import DAO.VeiculoDAO;
import Modelo.Carro;
import Modelo.FiltroVeiculo;
import Modelo.Moto;
import Modelo.Veiculo;
import Vizualizacao.Aviso;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TesteVeiculo {

    private static final StringBuilder relatorio = new StringBuilder();
    private static final VeiculoDAO dao = new VeiculoDAO();

    // Placas usadas só neste teste
    private static final String UNO    = "TST-0001";  // Carro  Fiat Uno       2020  120.0  5 lugares
    private static final String CG     = "TST-0002";  // Moto   Honda CG 160   2021   80.0
    private static final String MOBI   = "TST-0003";  // Carro  Fiat Mobi      2020  100.0  4 lugares
    private static final String ONIX   = "TST-0004";  // Carro  Chevrolet Onix 2022  150.0  5 lugares
    private static final List<String> TODAS = List.of(UNO, CG, MOBI, ONIX);

    private static void verificar(String descricao, boolean passou) {
        relatorio.append(passou ? "OK       " : "FALHOU   ")
                .append(descricao)
                .append("\n");
    }

    // Faz a busca e confere quais placas de teste apareceram (ignora veículos reais do banco)
    private static void verificarBusca(String descricao, FiltroVeiculo filtro,
                                       List<String> devemAparecer) throws SQLException {
        ArrayList<Veiculo> resultado = dao.buscar(filtro);

        ArrayList<String> placas = new ArrayList<>();
        for (Veiculo v : resultado) {
            placas.add(v.getPlaca());
        }

        boolean ok = true;
        for (String placa : TODAS) {
            boolean esperada = devemAparecer.contains(placa);
            if (placas.contains(placa) != esperada) {
                ok = false;
            }
        }
        verificar(descricao, ok);
    }

    private static void limpar() throws SQLException {
        for (String placa : TODAS) {
            dao.deletar(placa);
        }
    }

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
            limpar();   // sobra de uma execução anterior

            // ---------- Inserir e ler ----------
            dao.inserir(new Carro(120.0, UNO, "Fiat", "2020", "SP", "Uno", "Branco", "1.0",
                    "Carro econômico", "Popular", 5));
            dao.inserir(new Moto(80.0, CG, "Honda", "2021", "SP", "CG 160", "Preta", "160cc",
                    "Moto urbana", "Urbana"));
            dao.inserir(new Carro(100.0, MOBI, "Fiat", "2020", "RJ", "Mobi", "Vermelho", "1.0",
                    "Compacto", "Popular", 4));
            dao.inserir(new Carro(150.0, ONIX, "Chevrolet", "2022", "SP", "Onix", "Prata", "1.4",
                    "Sedan confortável", "Sedan", 5));

            Veiculo lidoCarro = dao.lerVeiculo(UNO);
            verificar("lerVeiculo devolve um Carro para a placa de carro", lidoCarro instanceof Carro);
            if (lidoCarro instanceof Carro carro) {
                verificar("passageiros do carro salvos e lidos (5)", carro.getPassageiros() == 5);
            }
            if (lidoCarro != null) {
                verificar("montadora lida corretamente (Fiat)", "Fiat".equals(lidoCarro.getMontadora()));
                verificar("ano lido corretamente (2020)", "2020".equals(lidoCarro.getAno()));
                verificar("modelo lido corretamente (Uno)", "Uno".equals(lidoCarro.getModelo()));
                verificar("valor lido corretamente (120.0)", Math.abs(lidoCarro.getValor() - 120.0) < 0.001);
            }

            Veiculo lidoMoto = dao.lerVeiculo(CG);
            verificar("lerVeiculo devolve uma Moto para a placa de moto", lidoMoto instanceof Moto);
            verificar("a moto NÃO vira Carro", !(lidoMoto instanceof Carro));

            verificar("lerVeiculo de placa inexistente devolve null", dao.lerVeiculo("NAO-EXISTE") == null);

            // ---------- Placa duplicada ----------
            boolean rejeitou = false;
            try {
                dao.inserir(new Moto(50.0, CG, "2000", "Outra", "SP", "X", "Azul", "100cc", "d", "Urbana"));
            } catch (SQLException e) {
                rejeitou = true;
            }
            verificar("placa duplicada é rejeitada (chave primária)", rejeitou);

            // ---------- Listar ----------
            ArrayList<Veiculo> todos = dao.buscar(new FiltroVeiculo());
            ArrayList<String> placasListadas = new ArrayList<>();
            for (Veiculo v : todos) {
                placasListadas.add(v.getPlaca());
            }
            verificar("listarVeiculos contém os 4 veículos de teste", placasListadas.containsAll(TODAS));

            // ---------- Filtros ----------
            verificarBusca("filtro vazio devolve tudo", new FiltroVeiculo(), TODAS);

            FiltroVeiculo f = new FiltroVeiculo();
            f.setMotoCarro("carro");   // minúsculo de propósito
            verificarBusca("motoCarro = carro (minúsculo) só traz carros", f, List.of(UNO, MOBI, ONIX));

            f = new FiltroVeiculo();
            f.setMotoCarro("MOTO");
            verificarBusca("motoCarro = MOTO só traz motos", f, List.of(CG));

            f = new FiltroVeiculo();
            f.setMontadora("fiat");
            verificarBusca("montadora = fiat (minúsculo)", f, List.of(UNO, MOBI));

            f = new FiltroVeiculo();
            f.setMontadora("FIAT");
            f.setModelo("uno");
            verificarBusca("montadora + modelo juntos", f, List.of(UNO));

            f = new FiltroVeiculo();
            f.setAno("2020");
            verificarBusca("ano = 2020", f, List.of(UNO, MOBI));

            f = new FiltroVeiculo();
            f.setLocalizacao("rj");
            verificarBusca("localizacao = rj", f, List.of(MOBI));

            f = new FiltroVeiculo();
            f.setCor("branco");
            verificarBusca("cor = branco", f, List.of(UNO));

            f = new FiltroVeiculo();
            f.setMotorizacao("1.0");
            verificarBusca("motorizacao = 1.0", f, List.of(UNO, MOBI));

            f = new FiltroVeiculo();
            f.setCategoria("sedan");
            verificarBusca("categoria = sedan", f, List.of(ONIX));

            f = new FiltroVeiculo();
            f.setValorMin(90.0);
            f.setValorMax(130.0);
            verificarBusca("valor entre 90 e 130", f, List.of(UNO, MOBI));

            f = new FiltroVeiculo();
            f.setValorMin(120.0);
            verificarBusca("só valorMin = 120 (inclusivo)", f, List.of(UNO, ONIX));

            f = new FiltroVeiculo();
            f.setValorMax(100.0);
            verificarBusca("só valorMax = 100 (inclusivo)", f, List.of(CG, MOBI));

            f = new FiltroVeiculo();
            f.setPassageirosMin(5);
            verificarBusca("passageirosMin = 5 (a moto fica de fora)", f, List.of(UNO, ONIX));

            f = new FiltroVeiculo();
            f.setMontadora("Fiat");
            f.setPassageirosMin(5);
            verificarBusca("fiat + passageirosMin 5", f, List.of(UNO));

            f = new FiltroVeiculo();
            f.setMontadora("Fiat");
            f.setModelo("   ");   // texto em branco deve ser ignorado
            verificarBusca("texto em branco é ignorado", f, List.of(UNO, MOBI));

            f = new FiltroVeiculo();
            f.setMontadora("Ferrari");
            verificarBusca("filtro sem resultado não traz nenhum veículo de teste", f, List.of());

            // ---------- Deletar ----------
            verificar("deletar existente devolve true", dao.deletar(UNO));
            verificar("deletar inexistente devolve false", !dao.deletar(UNO));
            verificar("lerVeiculo devolve null depois de deletar", dao.lerVeiculo(UNO) == null);

            limpar();   // não deixa lixo no banco
            Aviso.informacao(relatorio.toString());

        } catch (SQLException e) {
            Aviso.erro("Erro inesperado: " + e.getMessage());
        }
    }
}