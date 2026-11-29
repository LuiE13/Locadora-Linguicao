package Vizualizacao;

import javax.swing.*;
import javax.swing.*;
import java.awt.*;
public class EscolhaFunc {
    public static int mostrar() {

        // 2) Texto com HTML: peso, cor, tamanho e quebra de linha
        String mensagem = "<html><div style='text-align:center; width:400px'>"
                + "<h1 style='color:#d96b11'>Funcionario</h1>"
                + "<p>Bem-vindo! Escolha uma opção:</p>"
                + "</div></html>";

        // 3) Botões (HTML também funciona aqui)
        String[] opcoes = {
                "<html><center>Vizualizar Locacoes<br><small>Você pode ver<br>locações e suas informações</small></center></html>",
                "<html><center>Administrar Carros<br><small>Você pode cadastrar veiculos<br>e ver suas informações</small></center></html>",
                "<html><center>Vizualizar Clientes<br><small>Você terá<br>acesso a data de <br>nascimento e ao nome</small></center></html>"
        };

        // 4) Mostra e devolve o índice do botão clicado
        return JOptionPane.showOptionDialog(
                null,                          // janela "pai"
                mensagem,                      // conteúdo
                "Funcionario",                    // título da janela
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,     // sem ícone padrão
                null,                          // aqui entraria um ImageIcon (logo)
                opcoes,
                opcoes[0]);                    // botão selecionado por padrão
    }
}
