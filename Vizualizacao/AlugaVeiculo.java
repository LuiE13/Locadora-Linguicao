package Vizualizacao;

import Controle.Datas;
import Controle.LocacaoControle;
import Modelo.Cliente;
import Modelo.Locacao;
import Modelo.Periodo;
import Modelo.Veiculo;

import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * O que acontece quando o cliente clica em "Alugar" no cartão de um veículo:
 *   1) datas  - se o cliente já escolheu um período antes, usa ele; senão pergunta agora
 *   2) pagamento
 *   3) resumo com o total e confirmação
 * Devolve a locação salva, ou null se o cliente desistiu (ou deu erro).
 */
public class AlugaVeiculo {

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    public static Locacao mostrar(Veiculo veiculo, Cliente cliente, Periodo periodoEscolhido) {
        LocacaoControle controle = new LocacaoControle();
        String nomeVeiculo = veiculo.getAno() + " " + veiculo.getMontadora() + " " + veiculo.getModelo();

        try {
            // 1) datas
            Periodo periodo = periodoEscolhido;
            if (periodo == null) {
                periodo = pedirPeriodo(controle, veiculo, nomeVeiculo);
            } else {
                controle.validarPeriodo(veiculo, periodo);   // mesmas regras, mesmo para datas já escolhidas
            }
            if (periodo == null) {
                return null;
            }

            // 2) pagamento
            String metodo = escolherPagamento();
            if (metodo == null) {
                return null;
            }

            // 3) resumo
            double total = LocacaoControle.calcularPreco(veiculo, periodo);
            long dias = LocacaoControle.dias(periodo);
            String resumo = nomeVeiculo
                    + "\nPeríodo: " + Datas.formatar(periodo.inicio()) + " a " + Datas.formatar(periodo.fim())
                    + " (" + dias + (dias == 1 ? " dia)" : " dias)")
                    + "\nPagamento: " + metodo
                    + "\nTotal: " + MOEDA.format(total);
            String[] botoes = {"Confirmar aluguel", "←"};
            int ok = JOptionPane.showOptionDialog(null, resumo, "Confirmar locação",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, botoes, botoes[0]);
            if (ok != 0) {
                return null;
            }

            Locacao locacao = controle.alugar(veiculo, cliente, periodo, metodo);
            Aviso.informacao("Locação realizada!\nTotal: " + MOEDA.format(locacao.getPreco()));
            return locacao;

        } catch (IllegalArgumentException e) {
            Aviso.erro(e.getMessage());
        } catch (SQLException e) {
            Aviso.erro(e.getMessage());
        }
        return null;
    }

    // Pergunta as datas até ficarem válidas (ou o cliente cancelar). Mantém o que foi digitado após um erro.
    private static Periodo pedirPeriodo(LocacaoControle controle, Veiculo veiculo, String nomeVeiculo)
            throws SQLException {
        String[] rotulos = {"Data de início (dd/mm/aaaa):", "Data final (dd/mm/aaaa):"};
        boolean[] ehSenha = {false, false};
        String[] valores = null;

        while (true) {
            valores = Formulario.mostrar("Alugar " + nomeVeiculo, rotulos, ehSenha, valores);
            if (valores == null) {
                return null;
            }
            try {
                Periodo periodo = new Periodo(Datas.ler(valores[0]), Datas.ler(valores[1]));
                controle.validarPeriodo(veiculo, periodo);
                return periodo;
            } catch (IllegalArgumentException e) {
                Aviso.erro(e.getMessage());
            }
        }
    }

    private static String escolherPagamento() {
        String[] botoes = {"CREDITO", "DEBITO", "PIX", "←"};
        int escolha = JOptionPane.showOptionDialog(null, "Como você vai pagar?", "Pagamento",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, botoes, botoes[0]);
        return (escolha >= 0 && escolha <= 2) ? botoes[escolha] : null;
    }
}
