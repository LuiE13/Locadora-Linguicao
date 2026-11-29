package Vizualizacao;


import Modelo.Cliente;
import Modelo.Periodo;

import java.time.LocalDate;

public class CadastroCliente {
    public static void mostrar(){

        String[] rotulos = {"Nome:", "CNH:", "Data De Nascimento(dd/mm/aaaa):"};
        boolean[] ehSenha = {false, false, false};

        String[] dados = Formulario.mostrar("Cadastro de cliente", rotulos, ehSenha);

        if (dados == null) {
            return;  // clicou em "←": volta para a tela anterior
        }
        Cliente cliente = new Cliente(dados[0], dados[1], LocalDate.parse(dados[2]));

        if (true){
            while (true){
                int escolha = EscolhaCliente.mostrar();
                if (escolha == 0) {
                    NavegaVeiculos.mostrarParaCliente(cliente, null);
                } else if (escolha == 1) {

                } else if (escolha == 2) {
                    NavegaClientes.mostrar();
                } else {
                    break;
                }
            }
        }else {
            Aviso.erro("Cadastro Errado");
            mostrar();
        }
    }
}
