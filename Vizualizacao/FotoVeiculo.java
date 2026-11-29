package Vizualizacao;

import Modelo.Moto;
import Modelo.Veiculo;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * O quadrado da "foto": desenha um carro ou uma moto conforme o tipo do veículo.
 * Tudo é desenhado por código, então não depende de arquivos de imagem.
 */
public class FotoVeiculo extends JPanel {

    public static final int TAMANHO = 140;

    private static final Color FUNDO_CARRO = new Color(0xDCE9F7);
    private static final Color DESENHO_CARRO = new Color(0x2F5D8C);
    private static final Color FUNDO_MOTO = new Color(0xFBE6D2);
    private static final Color DESENHO_MOTO = new Color(0xB35A1F);
    private static final Color FUNDO_VAZIO = new Color(0xE8E8E8);

    private Veiculo veiculo;

    public FotoVeiculo() {
        setPreferredSize(new Dimension(TAMANHO, TAMANHO));
        setOpaque(false);
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        boolean moto = veiculo instanceof Moto;
        Color fundo = veiculo == null ? FUNDO_VAZIO : (moto ? FUNDO_MOTO : FUNDO_CARRO);
        Color desenho = moto ? DESENHO_MOTO : DESENHO_CARRO;

        int largura = getWidth();
        int altura = getHeight();

        // o quadrado de fundo
        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, largura - 1, altura - 1, 18, 18);

        if (veiculo != null) {
            // a partir daqui desenhamos numa folha de 100 x 100, que se ajusta ao tamanho do quadrado
            g2.scale(largura / 100.0, altura / 100.0);
            g2.setColor(desenho);
            if (moto) {
                desenharMoto(g2, fundo);
            } else {
                desenharCarro(g2, fundo);
            }
        }
        g2.dispose();
    }

    private void desenharCarro(Graphics2D g2, Color fundo) {
        // carroceria
        g2.fill(new RoundRectangle2D.Double(10, 50, 80, 22, 10, 10));

        // cabine
        Path2D cabine = new Path2D.Double();
        cabine.moveTo(25, 51);
        cabine.lineTo(34, 32);
        cabine.lineTo(62, 32);
        cabine.lineTo(77, 51);
        cabine.closePath();
        g2.fill(cabine);

        // janelas (na cor do fundo, parecem "vazadas")
        g2.setColor(fundo);
        Path2D janelaTras = new Path2D.Double();
        janelaTras.moveTo(31, 49);
        janelaTras.lineTo(37, 36);
        janelaTras.lineTo(47, 36);
        janelaTras.lineTo(47, 49);
        janelaTras.closePath();
        g2.fill(janelaTras);

        Path2D janelaFrente = new Path2D.Double();
        janelaFrente.moveTo(51, 49);
        janelaFrente.lineTo(51, 36);
        janelaFrente.lineTo(60, 36);
        janelaFrente.lineTo(70, 49);
        janelaFrente.closePath();
        g2.fill(janelaFrente);

        // rodas: um aro na cor do fundo separa a roda da carroceria
        desenharRodaCheia(g2, fundo, 29, 73, 10);
        desenharRodaCheia(g2, fundo, 71, 73, 10);
    }

    private void desenharRodaCheia(Graphics2D g2, Color fundo, double cx, double cy, double raio) {
        g2.setColor(fundo);
        g2.fill(new Ellipse2D.Double(cx - raio - 2.5, cy - raio - 2.5, 2 * (raio + 2.5), 2 * (raio + 2.5)));
        g2.setColor(corDoDesenho());
        g2.fill(new Ellipse2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio));
        g2.setColor(fundo);
        g2.fill(new Ellipse2D.Double(cx - 3.5, cy - 3.5, 7, 7));
        g2.setColor(corDoDesenho());
    }

    private void desenharMoto(Graphics2D g2, Color fundo) {
        BasicStroke traco = new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        g2.setStroke(traco);

        // rodas (aros) com o miolo vazado e um cubo no centro
        g2.draw(new Ellipse2D.Double(11, 55, 26, 26));
        g2.draw(new Ellipse2D.Double(63, 55, 26, 26));
        g2.fill(new Ellipse2D.Double(21, 65, 6, 6));
        g2.fill(new Ellipse2D.Double(73, 65, 6, 6));

        // corpo numa peça só: banco, tanque e motor (o contorno arredonda as quinas)
        Path2D corpo = new Path2D.Double();
        corpo.moveTo(24, 52);    // ponta traseira do banco
        corpo.lineTo(44, 51);    // fim do banco
        corpo.lineTo(48, 43);    // sobe para o tanque
        corpo.lineTo(63, 43);    // topo do tanque
        corpo.lineTo(66, 51);    // frente do tanque
        corpo.lineTo(58, 58);    // desce para o motor
        corpo.lineTo(58, 71);    // frente do motor
        corpo.lineTo(40, 71);    // base do motor
        corpo.lineTo(38, 60);    // traseira do motor
        corpo.lineTo(27, 58);    // volta para o banco
        corpo.closePath();
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.fill(corpo);
        g2.draw(corpo);

        g2.setStroke(traco);

        // balança traseira: do cubo da roda de trás até o motor
        g2.draw(new Line2D.Double(24, 68, 40, 66));

        // garfo: do guidão até o cubo da roda da frente
        g2.draw(new Line2D.Double(66, 40, 76, 68));

        // guidão
        g2.draw(new Line2D.Double(61, 36, 69, 38));

        // farol
        g2.fill(new Ellipse2D.Double(67, 42, 8, 8));
    }

    private Color corDoDesenho() {
        return veiculo instanceof Moto ? DESENHO_MOTO : DESENHO_CARRO;
    }
}
