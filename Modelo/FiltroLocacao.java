package Modelo;

public class FiltroLocacao {
    private String metodoPag;   // "CREDITO", "DEBITO" ou "PIX" (null = não filtrar)
    private String cnh;

    public String getCnh() {
        return cnh;
    }

    public void setCnh(String cnh) {
        this.cnh = cnh;
    }

    public String getMetodoPag() { return metodoPag; }
    public void setMetodoPag(String metodoPag) { this.metodoPag = metodoPag; }
}