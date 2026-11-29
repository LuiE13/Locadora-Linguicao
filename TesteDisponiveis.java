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
import java.util.Collections;
import java.util.List;

public class TesteDisponiveis {

    private static final StringBuilder relatorio = new StringBuilder();
    private static final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final VeiculoDAO veiculoDAO = new VeiculoDAO();

    private static final String CNH = "TST-CNH-DISP";

    // Um veículo para cada situação em relação à janela principal: 10/12/2026 a 15/12/2026
    private static final String COBRE       = "TST-D01"; // Carro: locação 01/12 a 31/12 cobre a janela toda (ativa)
    private static final String INICIO      = "TST-D02"; // Moto:  05/12 a 12/12, invade o começo da janela
    private static final String FIM         = "TST-D03"; // Carro: 14/12 a 20/12, invade o fim da janela
    private static final String DENTRO      = "TST-D04"; // Carro: 11/12 a 12/12, inteira dentro da janela
    private static final String VESPERA     = "TST-D05"; // Moto:  01/12 a 09/12, termina na véspera
    private static final String DIA_SEGUINTE= "TST-D06"; // Carro: 16/12 a 20/12, começa no dia seguinte
    private static final String NUNCA       = "TST-D07"; // Carro: nunca foi alugado
    private static final String ENCOSTA_INI = "TST-D08"; // Moto:  01/12 a 10/12, termina NO dia em que a janela começa
    private static final String ENCOSTA_FIM = "TST-D09"; // Carro: 15/12 a 20/12, começa NO dia em que a janela termina
    private static final String PASSADO     = "TST-D10"; // Moto:  locação em 2025
    private static final String DUAS_LIVRES = "TST-D11"; // Carro: duas locações, nenhuma toca a janela
    private static final List<String> TODAS = List.of(COBRE, INICIO, FIM, DENTRO, VESPERA,
            DIA_SEGUINTE, NUNCA, ENCOSTA_INI, ENCOSTA_FIM, PASSADO, DUAS_LIVRES);

    private static void verificar(String descricao, boolean passou) {
        relatorio.append(passou ? "OK       " : "FALHOU   ")
                .append(descricao)
                .append("\n");
    }

    private static LocalDate d(String data) {
        return LocalDate.parse(data);   // "2026-12-10"
    }

    // Cria e salva uma locação; "ativa" varia de propósito para provar que a disponibilidade só olha as datas
    private static Locacao alugar(Veiculo veiculo, Cliente cliente, String inicio, String fim,
                                  boolean ativa) throws SQLException {
        Locacao locacao = new Locacao(d(inicio), d(fim), veiculo, cliente, ativa);
        locacao.setMetodoPag("PIX");
        locacao.setPreco(100.0);
        locacaoDAO.inserir(locacao);
        return locacao;
    }

    // Busca os disponíveis e confere, para cada veículo de teste, se aparece exatamente 1 vez (livre) ou 0 (ocupado)
    private static void verificarJanela(String descricao, String inicio, String fim,
                                        List<String> devemEstarLivres) throws SQLException {
        ArrayList<Veiculo> resultado = veiculoDAO.disponiveis(d(inicio), d(fim));

        ArrayList<String> placas = new ArrayList<>();
        for (Veiculo v : resultado) {
            placas.add(v.getPlaca());
        }

        boolean ok = true;
        for (String placa : TODAS) {
            int esperado = devemEstarLivres.contains(placa) ? 1 : 0;
            if (Collections.frequency(placas, placa) != esperado) {
                ok = false;
            }
        }
        verificar(descricao, ok);
    }

    private static void limpar() throws SQLException {
        for (Locacao l : locacaoDAO.listarLocacoes()) {
            if (CNH.equals(l.getCliente().getCnh()) || TODAS.contains(l.getVeiculo().getPlaca())) {
                locacaoDAO.deletar(l.getId());
            }
        }
        clienteDAO.deletar(CNH);
        for (String placa : TODAS) {
            veiculoDAO.deletar(placa);
        }
    }

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
            limpar();   // sobra de uma execução anterior

            // ---------- Preparação ----------
            Cliente cliente = new Cliente(CNH, "Carla Teste", LocalDate.of(1992, 7, 8));
            clienteDAO.inserir(cliente);

            Veiculo vCobre   = new Carro(120.0, COBRE, "Fiat", "2020", "SP", "Uno", "Branco", "1.0", "t", "Popular", 5);
            Veiculo vInicio  = new Moto(80.0, INICIO, "Honda", "2021", "SP", "CG 160", "Preta", "160cc", "t", "Urbana");
            Veiculo vFim     = new Carro(110.0, FIM, "Fiat", "2020", "SP", "Mobi", "Vermelho", "1.0", "t", "Popular", 4);
            Veiculo vDentro  = new Carro(130.0, DENTRO, "Chevrolet", "2022", "SP", "Onix", "Prata", "1.4", "t", "Sedan", 5);
            Veiculo vVespera = new Moto(85.0, VESPERA, "Yamaha", "2021", "RJ", "Fazer", "Azul", "250cc", "t", "Urbana");
            Veiculo vSeguinte= new Carro(115.0, DIA_SEGUINTE, "VW", "2019", "RJ", "Gol", "Cinza", "1.0", "t", "Popular", 5);
            Veiculo vNunca   = new Carro(140.0, NUNCA, "Toyota", "2023", "SP", "Etios", "Branco", "1.5", "t", "Sedan", 5);
            Veiculo vEncIni  = new Moto(90.0, ENCOSTA_INI, "Honda", "2022", "SP", "Biz", "Vermelha", "125cc", "t", "Urbana");
            Veiculo vEncFim  = new Carro(125.0, ENCOSTA_FIM, "Renault", "2021", "SP", "Kwid", "Laranja", "1.0", "t", "Popular", 4);
            Veiculo vPassado = new Moto(95.0, PASSADO, "Suzuki", "2020", "SP", "Yes", "Preta", "125cc", "t", "Urbana");
            Veiculo vDuas    = new Carro(135.0, DUAS_LIVRES, "Hyundai", "2022", "RJ", "HB20", "Prata", "1.0", "t", "Popular", 5);
            for (Veiculo v : List.of(vCobre, vInicio, vFim, vDentro, vVespera, vSeguinte, vNunca,
                    vEncIni, vEncFim, vPassado, vDuas)) {
                veiculoDAO.inserir(v);
            }

            Locacao locCobre = alugar(vCobre, cliente, "2026-12-01", "2026-12-31", true);
            alugar(vInicio,   cliente, "2026-12-05", "2026-12-12", false);
            alugar(vFim,      cliente, "2026-12-14", "2026-12-20", false);
            alugar(vDentro,   cliente, "2026-12-11", "2026-12-12", false);
            alugar(vVespera,  cliente, "2026-12-01", "2026-12-09", false);
            alugar(vSeguinte, cliente, "2026-12-16", "2026-12-20", false);
            alugar(vEncIni,   cliente, "2026-12-01", "2026-12-10", false);
            alugar(vEncFim,   cliente, "2026-12-15", "2026-12-20", false);
            alugar(vPassado,  cliente, "2025-01-01", "2025-01-05", false);
            alugar(vDuas,     cliente, "2026-11-01", "2026-11-05", false);
            alugar(vDuas,     cliente, "2026-12-20", "2026-12-25", false);
            // vNunca: nenhuma locação

            // ---------- Janela principal: 10/12 a 15/12, uma situação por linha ----------
            ArrayList<Veiculo> livres = veiculoDAO.disponiveis(d("2026-12-10"), d("2026-12-15"));
            ArrayList<String> placasLivres = new ArrayList<>();
            for (Veiculo v : livres) {
                placasLivres.add(v.getPlaca());
            }

            verificar("locação que COBRE a janela inteira bloqueia o veículo", !placasLivres.contains(COBRE));
            verificar("locação que invade o COMEÇO da janela bloqueia", !placasLivres.contains(INICIO));
            verificar("locação que invade o FIM da janela bloqueia", !placasLivres.contains(FIM));
            verificar("locação inteira DENTRO da janela bloqueia", !placasLivres.contains(DENTRO));
            verificar("locação que termina NO dia em que a janela começa bloqueia (bordas inclusivas)",
                    !placasLivres.contains(ENCOSTA_INI));
            verificar("locação que começa NO dia em que a janela termina bloqueia (bordas inclusivas)",
                    !placasLivres.contains(ENCOSTA_FIM));
            verificar("locação que termina na VÉSPERA não bloqueia", placasLivres.contains(VESPERA));
            verificar("locação que começa no DIA SEGUINTE não bloqueia", placasLivres.contains(DIA_SEGUINTE));
            verificar("locação antiga (2025) não bloqueia", placasLivres.contains(PASSADO));
            verificar("veículo que NUNCA foi alugado aparece", placasLivres.contains(NUNCA));
            verificar("veículo com duas locações fora da janela aparece uma única vez",
                    Collections.frequency(placasLivres, DUAS_LIVRES) == 1);

            boolean tiposCertos = true;
            for (Veiculo v : livres) {
                if (v.getPlaca().equals(NUNCA) && !(v instanceof Carro)) tiposCertos = false;
                if (v.getPlaca().equals(PASSADO) && !(v instanceof Moto)) tiposCertos = false;
            }
            verificar("os disponíveis voltam como Carro ou Moto corretamente", tiposCertos);

            // ---------- Outras janelas ----------
            verificarJanela("janela de um dia só (12/12)",
                    "2026-12-12", "2026-12-12",
                    List.of(FIM, VESPERA, DIA_SEGUINTE, NUNCA, ENCOSTA_INI, ENCOSTA_FIM, PASSADO, DUAS_LIVRES));

            verificarJanela("janela depois de todas as locações (2027): tudo livre",
                    "2027-01-01", "2027-01-05", TODAS);

            verificarJanela("janela enorme (2025 a 2027): só o que nunca foi alugado",
                    "2025-01-01", "2027-12-31", List.of(NUNCA));

            verificarJanela("janela 21/12 a 25/12: só a locação que cobre e a de 20/12 a 25/12 bloqueiam",
                    "2026-12-21", "2026-12-25",
                    List.of(FIM, VESPERA, DIA_SEGUINTE, NUNCA, ENCOSTA_INI, ENCOSTA_FIM, PASSADO, INICIO, DENTRO));

            // ---------- ativa não influencia ----------
            locacaoDAO.atualizaAtiva(locCobre.getId(), false);
            verificarJanela("locação marcada como NÃO ativa continua bloqueando as datas",
                    "2026-12-10", "2026-12-15",
                    List.of(VESPERA, DIA_SEGUINTE, NUNCA, PASSADO, DUAS_LIVRES));

            // ---------- Apagar a locação libera o veículo ----------
            verificar("deletar a locação que cobria a janela devolve true", locacaoDAO.deletar(locCobre.getId()));
            verificarJanela("depois de apagar a locação, o veículo volta a aparecer como livre",
                    "2026-12-10", "2026-12-15",
                    List.of(COBRE, VESPERA, DIA_SEGUINTE, NUNCA, PASSADO, DUAS_LIVRES));

            limpar();   // não deixa lixo no banco
            Aviso.informacao(relatorio.toString());

        } catch (SQLException e) {
            Aviso.erro("Erro inesperado: " + e.getMessage() + "\n\nResultado até aqui:\n" + relatorio);
        }
    }
}