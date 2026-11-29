package Vizualizacao;

import Modelo.Veiculo;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Cartão de um veículo:
 *   [ foto ]  ano montadora modelo        <- título
 *             descrição...
 *                                R$ 0,00  <- valor, embaixo à direita
 */
public class VeiculoCard extends CartaoPainel<Veiculo> {

    private final FotoVeiculo foto;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    public VeiculoCard() {
        this(new FotoVeiculo());
    }

    private VeiculoCard(FotoVeiculo foto) {
        super(foto);
        this.foto = foto;
        mostrar(null);
    }

    @Override
    public void mostrar(Veiculo veiculo) {
        foto.setVeiculo(veiculo);

        if (veiculo == null) {
            exibir("Nenhum veículo encontrado", "", "", null);
            return;
        }

        String descricao = veiculo.getDescricao();
        boolean semDescricao = descricao == null || descricao.isBlank();

        String detalhes = junta(veiculo.getCategoria(), veiculo.getCor(),
                veiculo.getMotorizacao(), veiculo.getPlaca());

        exibir(veiculo.getAno() + " " + veiculo.getMontadora() + " " + veiculo.getModelo(),
                detalhes.isEmpty() ? "" : "Detalhes: " + detalhes,
                semDescricao ? "Sem descrição." : descricao,
                moeda.format(veiculo.getValor()),
                semDescricao ? null : descricao);
    }
    private static String junta(String... partes) {
        StringBuilder sb = new StringBuilder();
        for (String p : partes) {
            if (p != null && !p.isBlank()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(p);
            }
        }
        return sb.toString();
    }
    public String getPreco() {
        return getRodape();
    }
}
