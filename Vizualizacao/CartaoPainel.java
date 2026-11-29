package Vizualizacao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * O esqueleto de todo "cartão":
 *   [ foto ]  título
 *             texto (várias linhas)
 *                           rodapé  <- embaixo à direita
 * Cada tipo de cartão (veículo, locação, cliente) só diz QUAL foto usa e COMO preencher os textos.
 */
public abstract class CartaoPainel<T> extends JPanel {

    private final JLabel lblTitulo = new JLabel();
    private final JTextArea txtTexto = new JTextArea();
    private final JLabel lblRodape = new JLabel();
    private final JLabel lblDetalhes = new JLabel();
    private final JButton btAcao = new JButton();          // botão opcional, à direita do rodapé
    private final JPanel areaAcao = new JPanel(new BorderLayout());
    protected CartaoPainel(JComponent foto) {
        setLayout(new BorderLayout(16, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0D0D0), 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        setPreferredSize(new Dimension(640, 172));

        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 21f));
        lblDetalhes.setFont(lblDetalhes.getFont().deriveFont(Font.PLAIN, 17f));
        lblDetalhes.setForeground(new Color(0x555555));
        txtTexto.setEditable(false);
        txtTexto.setFocusable(false);
        txtTexto.setLineWrap(true);
        txtTexto.setWrapStyleWord(true);
        txtTexto.setOpaque(false);
        txtTexto.setBorder(null);
        txtTexto.setForeground(new Color(0x555555));
        txtTexto.setFont(txtTexto.getFont().deriveFont(Font.PLAIN, 14f));

        lblRodape.setFont(lblRodape.getFont().deriveFont(Font.BOLD, 22f));
        lblRodape.setForeground(new Color(0x1B7F3B));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rodape.setOpaque(false);
        rodape.add(lblRodape);

        areaAcao.setOpaque(false);
        areaAcao.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        areaAcao.add(btAcao, BorderLayout.CENTER);
        areaAcao.setVisible(false);   // só aparece se alguém chamar setAcao(...)
        rodape.add(areaAcao);

        JPanel texto = new JPanel(new BorderLayout(0, 6));
        texto.setOpaque(false);
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.add(lblTitulo, BorderLayout.NORTH);
        cabecalho.add(lblDetalhes, BorderLayout.CENTER);
        texto.add(cabecalho, BorderLayout.NORTH);
        texto.add(txtTexto, BorderLayout.CENTER);
        texto.add(rodape, BorderLayout.SOUTH);

        add(foto, BorderLayout.WEST);
        add(texto, BorderLayout.CENTER);
    }

    /** Preenche o cartão com o item (ou mostra o aviso de "vazio" se for null). */
    public abstract void mostrar(T item);

    /** Usado pelas subclasses para escrever nos três lugares do cartão. */
    protected void exibir(String titulo, String texto, String rodape, String dica) {
        exibir(titulo, "", texto, rodape, dica);
    }

    protected void exibir(String titulo, String detalhes, String texto, String rodape, String dica) {
        lblTitulo.setText(titulo);
        lblDetalhes.setText(detalhes);
        lblDetalhes.setVisible(detalhes != null && !detalhes.isBlank());
        txtTexto.setText(texto);
        txtTexto.setToolTipText(dica);
        lblRodape.setText(rodape);
    }

    /** Mostra um botão (ex.: "Alugar") à direita do rodapé. */
    public void setAcao(String texto, Runnable acao) {
        btAcao.setText(texto);
        for (var ouvinte : btAcao.getActionListeners()) {
            btAcao.removeActionListener(ouvinte);
        }
        btAcao.addActionListener(e -> acao.run());
        areaAcao.setVisible(true);
    }

    public void setAcaoHabilitada(boolean habilitada) {
        btAcao.setEnabled(habilitada);
    }

    public String getTitulo() {
        return lblTitulo.getText();
    }

    public String getTexto() {
        return txtTexto.getText();
    }

    public String getRodape() {
        return lblRodape.getText();
    }
}
