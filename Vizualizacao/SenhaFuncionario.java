package Vizualizacao;

import Controle.VeiculoControle;

public class SenhaFuncionario {
    public static void mostrar(){
        VeiculoControle veiculoControle;
        String[] r = Formulario.mostrar("Acesso de funcionário",
                new String[]{"Senha:"}, new boolean[]{true});

        if (r ==null){
            return;
        }

    }
}
