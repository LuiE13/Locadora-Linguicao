package Modelo;

public class FiltroLocacao {
    private String metodoPag;   // "CREDITO", "DEBITO" ou "PIX" (null = não filtrar)

    public String getMetodoPag() { return metodoPag; }
    public void setMetodoPag(String metodoPag) { this.metodoPag = metodoPag; }
}