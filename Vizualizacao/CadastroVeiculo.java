package Vizualizacao;

import Controle.VeiculoControle;
import Modelo.Veiculo;

import javax.swing.JOptionPane;
import java.sql.SQLException;

/** Cadastro de veículo (só para o funcionário). Devolve o veículo salvo, ou null se cancelou. */
public class CadastroVeiculo {

    public static Veiculo mostrar(VeiculoControle controle) {
        String[] tipos = {"Carro", "Moto", "←"};
        int tipo = JOptionPane.showOptionDialog(null, "Que tipo de veículo você vai cadastrar?",
                "Novo veículo", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, tipos, tipos[0]);
        if (tipo != 0 && tipo != 1) {
            return null;   // "←" ou fechou a janela
        }

        boolean carro = tipo == 0;
        String[] rotulos = carro ? VeiculoControle.CAMPOS_CARRO : VeiculoControle.CAMPOS_MOTO;
        boolean[] ehSenha = new boolean[rotulos.length];   // nenhum campo é senha
        String[] valores = null;

        while (true) {
            valores = Formulario.mostrar(carro ? "Novo carro" : "Nova moto", rotulos, ehSenha, valores);
            if (valores == null) {
                return null;
            }
            try {
                Veiculo veiculo = controle.criar(carro, valores);
                controle.cadastrar(veiculo);
                return veiculo;
            } catch (IllegalArgumentException e) {
                Aviso.erro(e.getMessage());   // mostra o formulário de novo, com o que foi digitado
            } catch (SQLException e) {
                Aviso.erro(e.getMessage());
                return null;
            }
        }
    }
}
