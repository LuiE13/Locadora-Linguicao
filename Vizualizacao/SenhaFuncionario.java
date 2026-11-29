package Vizualizacao;



public class SenhaFuncionario {
    public static void mostrar(){

        String[] r = Formulario.mostrar("Acesso de funcionário",
                new String[]{"Senha:"}, new boolean[]{true});

        if (r ==null){
            return;
        }
        String s = r[0];
        if (s.equals("senhaFunc")){
            while (true){
                int escolha = EscolhaFunc.mostrar();
                if (escolha == 0) {
                    NavegaLocacoes.mostrar();
                } else if (escolha == 1) {
                    NavegaVeiculos.mostrar();
                } else if (escolha == 2) {
                    NavegaClientes.mostrar();
                } else {
                    break;
                }
            }
        }else {
            Aviso.erro("Senha incorreta");
            mostrar();
        }

    }
}
