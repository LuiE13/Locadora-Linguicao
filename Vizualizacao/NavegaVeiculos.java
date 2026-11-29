package Vizualizacao;

import Controle.VeiculoControle;
import Modelo.Cliente;
import Modelo.FiltroVeiculo;
import Modelo.Periodo;
import Modelo.Veiculo;

import java.sql.SQLException;
import java.util.List;

/**
 * Navega pelos veículos. Tem duas versões:
 *   mostrar()                              -> funcionário: botão "+" para cadastrar veículo
 *   mostrarParaCliente(cliente, periodo)   -> cliente: botão "Alugar" no cartão
 */
public class NavegaVeiculos extends NavegaLista<Veiculo> {

    private final VeiculoControle controle = new VeiculoControle();
    private Periodo periodo;   // só o cliente usa; null = sem filtro de datas

    public NavegaVeiculos(List<Veiculo> veiculos) {
        super("Veículos", veiculos, new VeiculoCard());
    }

    // ---------- funcionário ----------

    public static void mostrar() {
        lancar(() -> {
            NavegaVeiculos tela = new NavegaVeiculos(new VeiculoControle().listar(new FiltroVeiculo()));
            tela.permitirCadastro();
            return tela;
        });
    }

    private void permitirCadastro() {
        adicionarBotaoTopo("+", "Cadastrar veículo", () -> {
            Veiculo novo = CadastroVeiculo.mostrar(controle);
            if (novo != null) {
                try {
                    // recarrega a lista e vai direto para o veículo recém-cadastrado
                    recarregar(controle.listar(new FiltroVeiculo()),
                            v -> v.getPlaca().equals(novo.getPlaca()));
                } catch (SQLException e) {
                    Aviso.erro(e.getMessage());
                }
            }
        });
    }

    // ---------- cliente ----------

    /**
     * @param periodo datas que o cliente já escolheu (só aparecem os veículos livres nelas);
     *                null = mostra todos e as datas são perguntadas ao clicar em "Alugar".
     */
    public static void mostrarParaCliente(Cliente cliente, Periodo periodo) {
        lancar(() -> {
            VeiculoControle c = new VeiculoControle();
            List<Veiculo> lista = (periodo == null) ? c.listar(new FiltroVeiculo()) : c.disponiveis(periodo);
            NavegaVeiculos tela = new NavegaVeiculos(lista);
            tela.periodo = periodo;
            tela.permitirAluguel(cliente);
            return tela;
        });
    }

    private void permitirAluguel(Cliente cliente) {
        definirAcaoDoCartao("Alugar", veiculo -> {
            if (AlugaVeiculo.mostrar(veiculo, cliente, periodo) != null) {
                try {
                    // o veículo alugado pode ter saído da lista de disponíveis
                    List<Veiculo> lista = (periodo == null)
                            ? controle.listar(new FiltroVeiculo()) : controle.disponiveis(periodo);
                    recarregar(lista, null);
                } catch (SQLException e) {
                    Aviso.erro(e.getMessage());
                }
            }
        });
    }
}
