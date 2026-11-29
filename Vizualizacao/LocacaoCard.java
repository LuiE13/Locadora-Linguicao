package Vizualizacao;

import Modelo.Locacao;
import Modelo.Veiculo;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Cartão de uma locação:
 *   [ foto do veículo ]  ano montadora modelo
 *                        Período: 05/12/2026 a 10/12/2026
 *                        Cliente: Maria (CNH 123)
 *                        Pagamento: PIX  ·  Ativa
 *                                              R$ 600,00  <- preço da locação
 */
public class LocacaoCard extends CartaoPainel<Locacao> {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final FotoVeiculo foto;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    public LocacaoCard() {
        this(new FotoVeiculo());
    }

    private LocacaoCard(FotoVeiculo foto) {
        super(foto);
        this.foto = foto;
        mostrar(null);
    }

    @Override
    public void mostrar(Locacao locacao) {
        if (locacao == null) {
            foto.setVeiculo(null);
            exibir("Nenhuma locação encontrada", "", "", null);
            return;
        }

        Veiculo v = locacao.getVeiculo();
        foto.setVeiculo(v);

        String titulo = (v == null)
                ? "Veículo não informado"
                : v.getAno() + " " + v.getMontadora() + " " + v.getModelo();

        String cliente = (locacao.getCliente() == null)
                ? "não informado"
                : locacao.getCliente().getNome() + ((locacao.getCliente().getDataNasc() == null) ? "" : Period.between(locacao.getCliente().getDataNasc(), LocalDate.now()).getYears() + " anos");

        String pagamento = locacao.getMetodoPag() == null ? "não definido" : locacao.getMetodoPag();

        String texto = "Período: " + formatar(locacao.getDataInicio()) + " a " + formatar(locacao.getDataFinal())
                + "\nCliente: " + cliente
                + "\nPagamento: " + pagamento + "  ·  " + (locacao.isAtiva() ? "Ativa" : "Inativa");

        exibir(titulo, texto, moeda.format(locacao.getPreco()), null);
    }

    private static String formatar(LocalDate data) {
        return data == null ? "--" : data.format(DATA);
    }

    public String getPreco() {
        return getRodape();
    }
}
