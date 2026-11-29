package Modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;

public class Cliente {
    String nome;
    LocalDate dataNasc;
    String cnh;
    ArrayList<Locacao> locacoes;

    public Cliente( String cnh, String nome,LocalDate dataNasc) {
        this.nome = nome;
        this.dataNasc = dataNasc;
        this.cnh = cnh;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getDataNasc() {
        return dataNasc;
    }

    public String getCnh() {
        return cnh;
    }

    public ArrayList<Locacao> getLocacoes() {
        return locacoes;
    }
}
