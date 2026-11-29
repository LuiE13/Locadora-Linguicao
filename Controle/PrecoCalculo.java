package Controle;

import Modelo.Locacao;

public class PrecoCalculo {


    public static double calcularPreco(double valor,long dias, String metodo){
        double preco = 0;
        metodo.toUpperCase();
        switch (metodo){
            case "CREDITO":
                preco= valor*dias;
                break;
            case "DEBITO":
                preco= valor*dias*.95;
                break;
            case "PIX":
                preco = valor*dias*.90;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + metodo);
        }
        return preco;
    }
}
