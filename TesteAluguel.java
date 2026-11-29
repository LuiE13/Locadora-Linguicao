import Controle.ClienteControle;
import Controle.Datas;
import Controle.LocacaoControle;
import Controle.VeiculoControle;
import DAO.ClienteDAO;
import DAO.Conexao;
import DAO.LocacaoDAO;
import DAO.VeiculoDAO;
import Modelo.Carro;
import Modelo.Cliente;
import Modelo.Locacao;
import Modelo.Moto;
import Modelo.Periodo;
import Modelo.Veiculo;
import Vizualizacao.Aviso;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/** Testa as regras de negócio do aluguel e do cadastro de veículo (sem telas). */
public class TesteAluguel {

    private static final StringBuilder relatorio = new StringBuilder();

    private static final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final LocacaoDAO locacaoDAO = new LocacaoDAO();
    private static final LocacaoControle locacaoControle = new LocacaoControle();
    private static final VeiculoControle veiculoControle = new VeiculoControle();

    private static final String CARRO = "TAL-0001";   // diária 100
    private static final String NOVA  = "TAL-0002";   // criada pelo cadastro
    private static final String CNH   = "TAL-CNH-1";
    private static final String CNH_NOVA = "98765432100";   // cliente criado pelo cadastro
    private static final ClienteControle clienteControle = new ClienteControle();

    private static void verificar(String descricao, boolean passou) {
        relatorio.append(passou ? "OK       " : "FALHOU   ").append(descricao).append("\n");
    }

    private interface Acao { void executa() throws Exception; }

    // Confere que a ação lança IllegalArgumentException (e que a mensagem contém o trecho esperado)
    private static void verificarRecusa(String descricao, String trecho, Acao acao) {
        try {
            acao.executa();
            verificar(descricao, false);
        } catch (IllegalArgumentException e) {
            verificar(descricao, e.getMessage().toLowerCase().contains(trecho.toLowerCase()));
        } catch (Exception e) {
            verificar(descricao + " (erro inesperado: " + e + ")", false);
        }
    }

    private static void limpar() throws SQLException {
        try (Connection c = Conexao.conecta(); Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM Locacoes WHERE cnh = '" + CNH + "'");
            st.executeUpdate("DELETE FROM Veiculos WHERE placa IN ('" + CARRO + "','" + NOVA + "')");
            st.executeUpdate("DELETE FROM Clientes WHERE cnh IN ('" + CNH + "','" + CNH_NOVA + "')");
        }
    }

    private static Periodo periodo(int ini, int fim) {
        LocalDate hoje = LocalDate.now();
        return new Periodo(hoje.plusDays(ini), hoje.plusDays(fim));
    }

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
            limpar();

            Veiculo carro = new Carro(100.0, CARRO, "Teste", "2020", "SP", "Alugavel", "Branco", "1.0", null, "Popular", 5);
            veiculoDAO.inserir(carro);
            Cliente cliente = new Cliente(CNH, "Cliente Teste", LocalDate.of(1990, 1, 1));
            clienteDAO.inserir(cliente);

            // ---------- Datas ----------
            verificar("Datas.ler aceita 05/12/2026", Datas.ler("05/12/2026").equals(LocalDate.of(2026, 12, 5)));
            verificar("Datas.ler aceita espaços em volta", Datas.ler(" 05/12/2026 ").equals(LocalDate.of(2026, 12, 5)));
            verificarRecusa("Datas.ler recusa 31/02/2026", "inválida", () -> Datas.ler("31/02/2026"));
            verificarRecusa("Datas.ler recusa texto", "inválida", () -> Datas.ler("amanhã"));
            verificarRecusa("Datas.ler recusa vazio", "inválida", () -> Datas.ler(""));
            verificar("Datas.formatar devolve dd/mm/aaaa", Datas.formatar(LocalDate.of(2026, 12, 5)).equals("05/12/2026"));

            // ---------- Preço ----------
            verificar("1 dia (início = fim) conta 1", LocacaoControle.dias(periodo(5, 5)) == 1);
            verificar("5 a 7 conta 3 dias", LocacaoControle.dias(periodo(5, 7)) == 3);
            verificar("preço = diária x dias (3 x 100)",
                    Math.abs(LocacaoControle.calcularPreco(carro, periodo(5, 7)) - 300.0) < 0.001);

            // ---------- Regras do período ----------
            verificarRecusa("início no passado é recusado", "passado",
                    () -> locacaoControle.validarPeriodo(carro, periodo(-1, 3)));
            verificarRecusa("fim antes do início é recusado", "antes",
                    () -> locacaoControle.validarPeriodo(carro, periodo(5, 3)));
            verificarRecusa("período nulo é recusado", "informe",
                    () -> locacaoControle.validarPeriodo(carro, null));
            verificarRecusa("pagamento inválido é recusado", "pagamento",
                    () -> locacaoControle.alugar(carro, cliente, periodo(5, 7), "BOLETO"));
            verificarRecusa("cliente nulo é recusado", "obrigat",
                    () -> locacaoControle.alugar(carro, null, periodo(5, 7), "PIX"));
            verificar("nada foi salvo pelas tentativas recusadas",
                    locacaoDAO.locacoesDoVeiculo(CARRO).isEmpty());

            // ---------- Alugar ----------
            Locacao futura = locacaoControle.alugar(carro, cliente, periodo(5, 7), "PIX");
            verificar("alugar devolve a locação com id", futura.getId() > 0);
            verificar("preço salvo = 300", Math.abs(futura.getPreco() - 300.0) < 0.001);
            verificar("locação futura NÃO é ativa", !futura.isAtiva());

            Locacao lida = locacaoDAO.lerLocacao(futura.getId());
            verificar("locação foi gravada no banco com PIX e 300",
                    lida != null && "PIX".equals(lida.getMetodoPag()) && Math.abs(lida.getPreco() - 300.0) < 0.001);

            // sobreposição
            verificarRecusa("mesmo período é recusado (já alugado)", "alugado",
                    () -> locacaoControle.alugar(carro, cliente, periodo(5, 7), "PIX"));
            verificarRecusa("começa dentro de uma locação existente é recusado", "alugado",
                    () -> locacaoControle.alugar(carro, cliente, periodo(7, 9), "PIX"));
            verificarRecusa("termina no 1º dia de uma locação existente é recusado", "alugado",
                    () -> locacaoControle.validarPeriodo(carro, periodo(3, 5)));
            verificarRecusa("engloba uma locação existente é recusado", "alugado",
                    () -> locacaoControle.validarPeriodo(carro, periodo(4, 9)));

            // vizinhas (sem tocar) são aceitas
            Locacao antes = locacaoControle.alugar(carro, cliente, periodo(2, 4), "DEBITO");
            verificar("período colado ANTES (termina um dia antes) é aceito", antes.getId() > 0);
            Locacao depois = locacaoControle.alugar(carro, cliente, periodo(8, 8), "CREDITO");
            verificar("período colado DEPOIS (1 dia) é aceito, preço 100",
                    Math.abs(depois.getPreco() - 100.0) < 0.001);

            // hoje dentro do período => ativa
            Locacao emAndamento = locacaoControle.alugar(carro, cliente, periodo(0, 1), "PIX");
            verificar("começa hoje => ativa", emAndamento.isAtiva());
            verificar("3 locações futuras + 1 em andamento = 4 salvas", locacaoDAO.locacoesDoVeiculo(CARRO).size() == 4);

            // disponibilidade para o filtro de datas do cliente
            List<String> livresNoPeriodoOcupado = veiculoControle.disponiveis(periodo(5, 7)).stream().map(Veiculo::getPlaca).toList();
            verificar("disponiveis(período ocupado) NÃO traz o carro", !livresNoPeriodoOcupado.contains(CARRO));
            List<String> livresLonge = veiculoControle.disponiveis(periodo(100, 102)).stream().map(Veiculo::getPlaca).toList();
            verificar("disponiveis(período livre) traz o carro", livresLonge.contains(CARRO));

            // ---------- Cadastro de veículo ----------
            String[] carroOk = {"tal-0002", "Fiat", "Argo", "2024", "Cinza", "1.3", "Hatch", "SP", "135,50", "", "5"};
            Veiculo criado = veiculoControle.criar(true, carroOk);
            verificar("criar(carro) devolve Carro", criado instanceof Carro);
            verificar("placa vira maiúscula", NOVA.equals(criado.getPlaca()));
            verificar("valor com vírgula (135,50) é lido", Math.abs(criado.getValor() - 135.5) < 0.001);
            verificar("descrição em branco vira null", criado.getDescricao() == null);
            verificar("passageiros lidos (5)", criado instanceof Carro c && c.getPassageiros() == 5);

            String[] motoOk = {NOVA, "Honda", "Pop", "2020", "Preta", "110cc", "Urbana", "RJ", "50", "Simples"};
            verificar("criar(moto) devolve Moto", veiculoControle.criar(false, motoOk) instanceof Moto);

            verificarRecusa("campo obrigatório vazio é recusado", "montadora",
                    () -> veiculoControle.criar(true, new String[]{NOVA, "", "Argo", "2024", "Cinza", "1.3", "Hatch", "SP", "135", "", "5"}));
            verificarRecusa("ano com 2 dígitos é recusado", "ano",
                    () -> veiculoControle.criar(true, new String[]{NOVA, "Fiat", "Argo", "24", "Cinza", "1.3", "Hatch", "SP", "135", "", "5"}));
            verificarRecusa("valor com letras é recusado", "valor",
                    () -> veiculoControle.criar(true, new String[]{NOVA, "Fiat", "Argo", "2024", "Cinza", "1.3", "Hatch", "SP", "caro", "", "5"}));
            verificarRecusa("valor zero é recusado", "maior que zero",
                    () -> veiculoControle.criar(true, new String[]{NOVA, "Fiat", "Argo", "2024", "Cinza", "1.3", "Hatch", "SP", "0", "", "5"}));
            verificarRecusa("passageiros com letras é recusado", "passageiros",
                    () -> veiculoControle.criar(true, new String[]{NOVA, "Fiat", "Argo", "2024", "Cinza", "1.3", "Hatch", "SP", "135", "", "cinco"}));
            verificarRecusa("passageiros 0 é recusado", "pelo menos 1",
                    () -> veiculoControle.criar(true, new String[]{NOVA, "Fiat", "Argo", "2024", "Cinza", "1.3", "Hatch", "SP", "135", "", "0"}));
            verificarRecusa("formulário com quantidade errada de campos é recusado", "incompleto",
                    () -> veiculoControle.criar(true, motoOk));

            veiculoControle.cadastrar(criado);
            verificar("cadastrar salvou no banco", veiculoDAO.lerVeiculo(NOVA) != null);
            verificarRecusa("placa repetida é recusada", "já existe", () -> veiculoControle.cadastrar(criado));

            // ---------- Datas (regras sem veículo) ----------
            verificarRecusa("validarDatas recusa início no passado", "passado", () -> LocacaoControle.validarDatas(periodo(-1, 2)));
            verificarRecusa("validarDatas recusa fim antes do início", "antes", () -> LocacaoControle.validarDatas(periodo(4, 2)));
            try {
                LocacaoControle.validarDatas(periodo(0, 0));
                verificar("validarDatas aceita hoje até hoje", true);
            } catch (Exception e) {
                verificar("validarDatas aceita hoje até hoje", false);
            }

            // ---------- Cliente ----------
            String[] clienteOk = {"  Maria da Silva ", "987 654.321-00", "01/02/1990"};
            Cliente novo = clienteControle.criar(clienteOk);
            verificar("criar(cliente): nome sem espaços sobrando", "Maria da Silva".equals(novo.getNome()));
            verificar("criar(cliente): CNH só com números", CNH_NOVA.equals(novo.getCnh()));
            verificar("criar(cliente): nascimento lido (dd/mm/aaaa)", novo.getDataNasc().equals(LocalDate.of(1990, 2, 1)));
            verificarRecusa("nome vazio é recusado", "nome", () -> clienteControle.criar(new String[]{" ", CNH_NOVA, "01/02/1990"}));
            verificarRecusa("CNH com 10 números é recusada", "cnh", () -> clienteControle.criar(new String[]{"Ana", "1234567890", "01/02/1990"}));
            verificarRecusa("CNH com letras é recusada", "cnh", () -> clienteControle.criar(new String[]{"Ana", "ABCDEFGHIJK", "01/02/1990"}));
            verificarRecusa("nascimento em ISO (1990-02-01) é recusado", "inválida", () -> clienteControle.criar(new String[]{"Ana", CNH_NOVA, "1990-02-01"}));
            verificarRecusa("menor de 18 anos é recusado", "18 anos",
                    () -> clienteControle.criar(new String[]{"Ana", CNH_NOVA, Datas.formatar(LocalDate.now().minusYears(17))}));
            verificar("faz 18 anos hoje: aceito",
                    clienteControle.criar(new String[]{"Ana", CNH_NOVA, Datas.formatar(LocalDate.now().minusYears(18))}) != null);

            verificar("antes de cadastrar, a CNH não existe", !clienteControle.jaCadastrado(CNH_NOVA));
            Cliente salvo = clienteControle.cadastrarOuReconhecer(novo);
            verificar("cadastrarOuReconhecer salvou no banco", clienteDAO.lerCliente(CNH_NOVA) != null);
            verificar("o que foi salvo: nome, CNH e nascimento corretos",
                    salvo.getNome().equals("Maria da Silva") && clienteDAO.lerCliente(CNH_NOVA).getDataNasc().equals(LocalDate.of(1990, 2, 1)));
            verificar("depois de cadastrar, jaCadastrado = true", clienteControle.jaCadastrado(CNH_NOVA));
            Cliente de_volta = clienteControle.cadastrarOuReconhecer(clienteControle.criar(clienteOk));
            verificar("mesma CNH e mesmo nascimento: reconhece (não duplica)",
                    de_volta.getCnh().equals(CNH_NOVA)
                            && clienteDAO.listarClientes().stream().filter(c -> c.getCnh().equals(CNH_NOVA)).count() == 1);
            verificarRecusa("mesma CNH com outro nascimento é recusada", "outra data",
                    () -> clienteControle.cadastrarOuReconhecer(clienteControle.criar(new String[]{"Maria", CNH_NOVA, "02/02/1990"})));

            limpar();
            verificar("limpeza removeu tudo", veiculoDAO.lerVeiculo(CARRO) == null && veiculoDAO.lerVeiculo(NOVA) == null);
            Aviso.informacao(relatorio.toString());

        } catch (Exception e) {
            Aviso.erro("Erro inesperado: " + e);
        }
    }
}
