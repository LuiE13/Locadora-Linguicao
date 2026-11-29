package Vizualizacao;

import javax.swing.*;
import java.awt.*;

public class Formulario {

    // Retorna os valores digitados (na mesma ordem dos rótulos),
    // ou null se o usuário clicou em "←" ou fechou a janela.
    public static String[] mostrar(String titulo, String[] rotulos, boolean[] ehSenha) {
        return mostrar(titulo, rotulos, ehSenha, null);
    }

    // Igual ao de cima, mas os campos já vêm preenchidos com "iniciais" (pode ser null).
    // Serve para mostrar o formulário de novo, sem perder o que foi digitado, depois de um erro.
    public static String[] mostrar(String titulo, String[] rotulos, boolean[] ehSenha, String[] iniciais) {

        // Painel com 2 colunas: rótulo | campo
        JPanel painel = new JPanel(new GridLayout(rotulos.length, 2, 10, 10));
        JTextField[] campos = new JTextField[rotulos.length];

        for (int i = 0; i < rotulos.length; i++) {
            painel.add(new JLabel(rotulos[i]));

            // JPasswordField esconde o que é digitado
            campos[i] = ehSenha[i] ? new JPasswordField(15) : new JTextField(15);
            if (iniciais != null && iniciais[i] != null) {
                campos[i].setText(iniciais[i]);
            }
            painel.add(campos[i]);
        }

        String[] botoes = {"Confirmar", "←"};
        int escolha = JOptionPane.showOptionDialog(
                null, painel, titulo,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null, botoes, botoes[0]);

        if (escolha != 0) {
            return null;   // voltar (ou fechou)
        }

        String[] valores = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            if (campos[i] instanceof JPasswordField senha) {
                valores[i] = new String(senha.getPassword());   // getText() é obsoleto para senha
            } else {
                valores[i] = campos[i].getText().trim();
            }
        }
        return valores;
    }
}