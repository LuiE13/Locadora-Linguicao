package Modelo;

public abstract class Veiculo {
    double valor;
    String placa;
    String ano;
    String montadora;
    String localizacao;
    String modelo;
    String cor;
    String motorizacao;
    String descricao;
    String categoria;

    public Veiculo(
            double valor, String placa, String montadora, String ano, String localizacao, String modelo, String cor, String motorizacao, String descricao, String categoria
    ) {
        this.valor = valor;
        this.placa = placa;
        this.montadora = montadora;
        this.ano = ano;
        this.localizacao = localizacao;
        this.modelo = modelo;
        this.cor = cor;
        this.motorizacao = motorizacao;
        this.descricao = descricao;
        this.categoria = categoria;
    }

    public double getValor() {
        return valor;
    }

    public String getPlaca() {
        return placa;
    }

    public String getAno() {
        return ano;
    }

    public String getMontadora() {
        return montadora;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public String getModelo() {
        return modelo;
    }

    public String getCor() {
        return cor;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getMotorizacao() {
        return motorizacao;
    }

    public String getCategoria() {
        return categoria;
    }
}
