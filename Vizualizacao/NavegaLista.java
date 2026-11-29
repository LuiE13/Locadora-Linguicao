package Vizualizacao;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * A janela de navegação (feita a partir do NavegaFilmes) que serve para QUALQUER tipo de item:
 * ela só sabe andar numa lista; quem desenha o item é o cartão que ela recebe.
 * Não fala com o banco: recebe a lista pronta.
 */
public class NavegaLista<T> extends JDialog {

    private final CartaoPainel<T> card;
    private final Navegador<T> navegador;

    private JLabel lblPosicao;
    private JButton btVoltar, btPrimeiro, btAnterior, btProximo, btUltimo, btMenos10, btMais10;

    public NavegaLista(String titulo, List<T> itens, CartaoPainel<T> card) {
        this.card = card;
        this.navegador = new Navegador<>(itens);
        setTitle(titulo);
        inicializarComponentes();
        definirEventos();
        atualizarTela();
    }

    /** Usado pelos main das telas: ajusta o visual, cria a janela (pode lançar SQLException) e abre. */
    protected static void lancar(Callable<? extends JDialog> criarJanela) {
        SwingUtilities.invokeLater(() -> {
            try {
                JDialog janela = criarJanela.call();
                janela.setModal(true);
                janela.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
                janela.setVisible(true);
            } catch (Exception e) {
                Aviso.erro(e.getMessage());
            }
        });
    }

    public void inicializarComponentes() {
        setLayout(new BorderLayout(0, 8));

        btVoltar = new JButton("← Voltar");
        btVoltar.setToolTipText("Voltar");
        btPrimeiro = new JButton("Primeiro");
        btPrimeiro.setToolTipText("Primeiro");
        btAnterior = new JButton("Anterior");
        btAnterior.setToolTipText("Anterior");
        btProximo = new JButton("Próximo");
        btProximo.setToolTipText("Próximo");
        btUltimo = new JButton("Último");
        btUltimo.setToolTipText("Último");
        btMenos10 = new JButton("-10");
        btMenos10.setToolTipText("-10");
        btMais10 = new JButton("+10");
        btMais10.setToolTipText("+10");

        lblPosicao = new JLabel();

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(btVoltar);

        JPanel navegacao = new JPanel(new FlowLayout(FlowLayout.CENTER));
        navegacao.add(btPrimeiro);
        navegacao.add(btMenos10);
        navegacao.add(btAnterior);
        navegacao.add(lblPosicao);
        navegacao.add(btProximo);
        navegacao.add(btMais10);
        navegacao.add(btUltimo);

        JPanel centro = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        centro.add(card);

        add(topo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(navegacao, BorderLayout.SOUTH);

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    public void definirEventos() {
        btPrimeiro.addActionListener(e -> { navegador.primeiro(); atualizarTela(); });
        btAnterior.addActionListener(e -> { navegador.anterior(); atualizarTela(); });
        btProximo.addActionListener(e -> { navegador.proximo(); atualizarTela(); });
        btUltimo.addActionListener(e -> { navegador.ultimo(); atualizarTela(); });
        btMais10.addActionListener(e -> { navegador.avancar(10); atualizarTela(); });
        btMenos10.addActionListener(e -> { navegador.avancar(-10); atualizarTela(); });
        btVoltar.addActionListener(e -> dispose());
    }

    public void atualizarTela() {
        card.mostrar(navegador.atual());

        lblPosicao.setText(navegador.vazio()
                ? "0 de 0"
                : (navegador.posicao() + 1) + " de " + navegador.total());

        // desliga os botões que não têm para onde ir
        btPrimeiro.setEnabled(navegador.temAnterior());
        btMenos10.setEnabled(navegador.temAnterior());
        btAnterior.setEnabled(navegador.temAnterior());
        btProximo.setEnabled(navegador.temProximo());
        btMais10.setEnabled(navegador.temProximo());
        btUltimo.setEnabled(navegador.temProximo());
    }
}
