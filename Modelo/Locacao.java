package Modelo;


import java.time.LocalDate;

public class Locacao {
    int id;
    LocalDate dataInicio;
    LocalDate dataFinal;
    Veiculo veiculo;
    Cliente cliente;
    boolean ativa;
    double preco;
    String metodoPag;

    public String getMetodoPag() {
        return metodoPag;
    }

    public void setMetodoPag(String metodoPag) {
        this.metodoPag = metodoPag;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public Locacao(LocalDate dataInicio, LocalDate dataFinal, Veiculo veiculo, Cliente cliente, boolean ativa) {
        this.dataInicio = dataInicio;
        this.dataFinal = dataFinal;
        this.veiculo = veiculo;
        this.cliente = cliente;
        this.ativa = ativa;
    }
    public Locacao(int id, LocalDate dataInicio, LocalDate dataFinal, Veiculo veiculo, Cliente cliente, boolean ativa) {
        this.id = id;
        this.dataInicio = dataInicio;
        this.dataFinal = dataFinal;
        this.veiculo = veiculo;
        this.cliente = cliente;
        this.ativa = ativa;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    public int getId() {
        return id;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFinal() {
        return dataFinal;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public boolean isAtiva() {
        return ativa;
    }
}
