package Controle;

import Modelo.Locacao;

public class PrecoCalculo {
    Locacao lococacao;

    boolean calcularPreco(){
        String metodo = lococacao.getMetodoPag();

        switch (metodo){
            case "Credito":
                break;
            case "Debito":
                break;
            case "Pix":
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + metodo);
        }
        return true;
    }
}
