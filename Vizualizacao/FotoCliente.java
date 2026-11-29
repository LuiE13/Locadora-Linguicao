package Vizualizacao;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** O quadrado da "foto" do cliente: uma silhueta de pessoa desenhada por código. */
public class FotoCliente extends JPanel {

    private static final Color FUNDO = new Color(0xE3F1E4);
    private static final Color DESENHO = new Color(0x3E7D45);
    private static final Color FUNDO_VAZIO = new Color(0xE8E8E8);

    private boolean vazio = true;

    public FotoCliente() {
        setPreferredSize(new Dimension(FotoVeiculo.TAMANHO, FotoVeiculo.TAMANHO));
        setOpaque(false);
    }

    public void setVazio(boolean vazio) {
        this.vazio = vazio;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        g2.setColor(vazio ? FUNDO_VAZIO : FUNDO);
        RoundRectangle2D quadrado = new RoundRectangle2D.Double(0, 0, w, h, 18, 18);
        g2.fill(quadrado);

        if (!vazio) {
            g2.clip(quadrado);   // os ombros não passam das bordas arredondadas
            g2.scale(w / 100.0, h / 100.0);
            g2.setColor(DESENHO);
            g2.fill(new Ellipse2D.Double(34, 20, 32, 32));               // cabeça
            Area corpo = new Area(new Ellipse2D.Double(16, 58, 68, 70));  // ombros
            corpo.intersect(new Area(new RoundRectangle2D.Double(0, 0, 100, 100, 0, 0)));
            g2.fill(corpo);
        }
        g2.dispose();
    }
}
