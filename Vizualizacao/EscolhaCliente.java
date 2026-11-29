package Vizualizacao;

import javax.swing.*;

public class EscolhaCliente {
    public static int mostrar() {

        // 2) Texto com HTML: peso, cor, tamanho e quebra de linha
        String mensagem = "<html><div style='text-align:center; width:320px'>"
                + "<h1 style='color:#d96b11'>Cliente</h1>"
                + "<p>Bem-vindo! Escolha uma opção:</p>"
                + "</div></html>";

        // 3) Botões (HTML também funciona aqui)
        String[] opcoes = {
                "<html><center>Vizualizar Carros<br><small>Todos os Veiculos<br>estejam ocupados ou não</small></center></html>",
                "<html><center>Escolher Datas<br><small>Você vai ver os veiculos<br>disponiveis na data escolhida</small></center></html>"
        };

        // 4) Mostra e devolve o índice do botão clicado
        return JOptionPane.showOptionDialog(
                null,                          // janela "pai"
                mensagem,                      // conteúdo
                "Cliente",                    // título da janela
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,     // sem ícone padrão
                null,                          // aqui entraria um ImageIcon (logo)
                opcoes,
                opcoes[0]);                    // botão selecionado por padrão
    }
}
