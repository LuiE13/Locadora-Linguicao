package Vizualizacao;

import Controle.ClienteControle;
import Modelo.Cliente;
import Modelo.Periodo;

import java.sql.SQLException;

public class CadastroCliente {

    public static void mostrar() {
        Cliente cliente = pedirCliente();
        if (cliente == null) {
            return;  // clicou em "←": volta para a tela anterior
        }

        while (true) {
            int escolha = EscolhaCliente.mostrar();
            if (escolha == 0) {
                NavegaVeiculos.mostrarParaCliente(cliente, null);          // todos; as datas são pedidas ao alugar
            } else if (escolha == 1) {
                Periodo periodo = PedePeriodo.mostrar("Escolher datas", null);
                if (periodo != null) {
                    NavegaVeiculos.mostrarParaCliente(cliente, periodo);   // só os livres nessas datas
                }
            } else {
                break;
            }
        }
    }

    // Mostra o formulário até os dados ficarem válidos; salva (ou reconhece) o cliente no banco.
    // Devolve null se a pessoa cancelou.
    private static Cliente pedirCliente() {
        ClienteControle controle = new ClienteControle();
        boolean[] ehSenha = new boolean[ClienteControle.CAMPOS.length];
        String[] dados = null;

        while (true) {
            dados = Formulario.mostrar("Cadastro de cliente", ClienteControle.CAMPOS, ehSenha, dados);
            if (dados == null) {
                return null;
            }
            try {
                Cliente digitado = controle.criar(dados);
                boolean jaTinha = controle.jaCadastrado(digitado.getCnh());
                Cliente cliente = controle.cadastrarOuReconhecer(digitado);
                Aviso.informacao(jaTinha
                        ? "Bem-vindo de volta, " + cliente.getNome() + "!"
                        : "Cadastro realizado, " + cliente.getNome() + "!");
                return cliente;
            } catch (IllegalArgumentException e) {
                Aviso.erro(e.getMessage());
            } catch (SQLException e) {
                Aviso.erro(e.getMessage());
                return null;
            }
        }
    }
}
