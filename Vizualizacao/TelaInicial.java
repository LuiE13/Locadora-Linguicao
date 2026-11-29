package Vizualizacao;

import javax.swing.*;
import java.awt.*;

public class TelaInicial {

    // Retorna 0 = cliente, 1 = funcionário, -1 = fechou a janela
    public static int mostrar() {

        // 2) Texto com HTML: peso, cor, tamanho e quebra de linha
        String mensagem = "<html><div style='text-align:center; width:320px'>"
                + "<h1 style='color:#d96b11'>Locadora</h1>"
                + "<p>Bem-vindo! Escolha uma opção:</p>"
                + "</div></html>";

        // 3) Botões (HTML também funciona aqui)
        String[] opcoes = {
                "<html><center>Sou um cliente<br><small>quero me cadastrar para<br>alugar um veículo</small></center></html>",
                "<html><center>Sou funcionário<br><small>quero administrar<br>veículos e locações</small></center></html>"
        };

        // 4) Mostra e devolve o índice do botão clicado
        return JOptionPane.showOptionDialog(
                null,                          // janela "pai"
                mensagem,                      // conteúdo
                "Locadora",                    // título da janela
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,     // sem ícone padrão
                null,                          // aqui entraria um ImageIcon (logo)
                opcoes,
                opcoes[0]);                    // botão selecionado por padrão
    }
}