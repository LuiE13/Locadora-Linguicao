package Vizualizacao;

import Controle.VeiculoControle;
import Modelo.*;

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
        permitirFiltro();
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
    private FiltroVeiculo filtroAtual = new FiltroVeiculo();
    private String[] ultimosValoresFiltro = null; // keeps previous inputs filled when editing filters



    private void permitirFiltro() {
        adicionarBotaoTopo("Filtrar", "Filtrar ou limpar filtros", () -> {
            String[] campos = {
                    "Tipo (CARRO / MOTO):",
                    "Montadora:",
                    "Modelo:",
                    "Categoria:",
                    "Localização:",
                    "Preço Mínimo:",
                    "Preço Máximo:"
            };
            boolean[] senhas = new boolean[campos.length];

            String[] res = Formulario.mostrar("Filtrar Veículos (deixe vazio para ignorar)", campos, senhas, ultimosValoresFiltro);
            if (res == null) {
                return; // user clicked "←"
            }

            try {
                FiltroVeiculo novoFiltro = new FiltroVeiculo();
                novoFiltro.setMotoCarro(res[0]);
                novoFiltro.setMontadora(res[1]);
                novoFiltro.setModelo(res[2]);
                novoFiltro.setCategoria(res[3]);
                novoFiltro.setLocalizacao(res[4]);
                if (!res[5].isBlank()) novoFiltro.setValorMin(Double.parseDouble(res[5].replace(",", ".")));
                if (!res[6].isBlank()) novoFiltro.setValorMax(Double.parseDouble(res[6].replace(",", ".")));

                this.filtroAtual = novoFiltro;
                this.ultimosValoresFiltro = res;

                List<Veiculo> filtrados = controle.listar(filtroAtual);

                // If client already chose dates, keep only vehicles available in that period
                if (periodo != null) {
                    List<Veiculo> livres = controle.disponiveis(periodo);
                    filtrados.removeIf(v -> livres.stream().noneMatch(l -> l.getPlaca().equals(v.getPlaca())));
                }

                recarregar(filtrados, null);
            } catch (NumberFormatException e) {
                Aviso.erro("Preço mínimo/máximo inválido. Digite apenas números.");
            } catch (SQLException e) {
                Aviso.erro(e.getMessage());
            }
        });
    }

    private void permitirAluguel(Cliente cliente) {
        adicionarBotaoTopo("Minhas Locações", "Ver minhas locações", () -> {
            try {
                FiltroLocacao filtro = new FiltroLocacao();
                filtro.setCnh(cliente.getCnh());
                List<Locacao> minhas = new Controle.LocacaoControle().listar(filtro);

                // Opens a NavegaLista using your existing LocacaoCard!
                NavegaLista.lancar(() -> new NavegaLista<>("Minhas Locações", minhas, new LocacaoCard()) {});
            } catch (SQLException e) {
                Aviso.erro(e.getMessage());
            }
        });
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
