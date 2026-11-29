package Controle;

import Vizualizacao.CadastroCliente;
import Vizualizacao.SenhaFuncionario;
import Vizualizacao.TelaInicial;

public class TelasFlow {
    public static void iniciar() {
        while (true){
            int escolha = TelaInicial.mostrar();
            if (escolha == 0) {
                CadastroCliente.mostrar();
            } else if (escolha == 1) {
                SenhaFuncionario.mostrar();
            } else {
                break;
            }// when it returns, the loop shows the start screen again
        }

    }
}
