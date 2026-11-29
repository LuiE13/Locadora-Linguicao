package Vizualizacao;




public class CadastroCliente {
    public static void mostrar(){

        String[] rotulos = {"Nome:", "CPF:", "Telefone:"};
        boolean[] ehSenha = {false, false, false};

        String[] dados = Formulario.mostrar("Cadastro de cliente", rotulos, ehSenha);

        if (dados == null) {
            return;  // clicou em "←": volta para a tela anterior
        }

        TelaCarros.mostrar();
    }
}
