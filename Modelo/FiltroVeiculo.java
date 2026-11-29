package Modelo;

public class FiltroVeiculo {
    // Filtros de texto (igualdade, sem diferenciar maiúsculas de minúsculas)
    private String motoCarro;   // "CARRO" ou "MOTO"
    private String ano;
    private String montadora;
    private String localizacao;
    private String modelo;
    private String cor;
    private String motorizacao;
    private String categoria;

    // Filtros numéricos (null = não filtrar)
    private Double valorMin;
    private Double valorMax;
    private Integer passageirosMin;

    public String getMotoCarro() { return motoCarro; }
    public void setMotoCarro(String motoCarro) { this.motoCarro = motoCarro; }

    public String getAno() { return ano; }
    public void setAno(String ano) { this.ano = ano; }

    public String getMontadora() { return montadora; }
    public void setMontadora(String montadora) { this.montadora = montadora; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public String getMotorizacao() { return motorizacao; }
    public void setMotorizacao(String motorizacao) { this.motorizacao = motorizacao; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Double getValorMin() { return valorMin; }
    public void setValorMin(Double valorMin) { this.valorMin = valorMin; }

    public Double getValorMax() { return valorMax; }
    public void setValorMax(Double valorMax) { this.valorMax = valorMax; }

    public Integer getPassageirosMin() { return passageirosMin; }
    public void setPassageirosMin(Integer passageirosMin) { this.passageirosMin = passageirosMin; }
}