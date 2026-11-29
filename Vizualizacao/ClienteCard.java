package Vizualizacao;

import Modelo.Cliente;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * Cartão de um cliente:
 *   [ silhueta ]  Nome
 *                 CNH: 123456
 *                 Nascimento: 01/02/1990
 *                                      34 anos  <- idade, embaixo à direita
 */
public class ClienteCard extends CartaoPainel<Cliente> {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final FotoCliente foto;

    public ClienteCard() {
        this(new FotoCliente());
    }

    private ClienteCard(FotoCliente foto) {
        super(foto);
        this.foto = foto;
        mostrar(null);
    }

    @Override
    public void mostrar(Cliente cliente) {
        foto.setVazio(cliente == null);

        if (cliente == null) {
            exibir("Nenhum cliente encontrado", "", "", null);
            return;
        }

        LocalDate nasc = cliente.getDataNasc();
        String texto = "\nNascimento: " + (nasc == null ? "--" : nasc.format(DATA));
        String idade = (nasc == null) ? "" : Period.between(nasc, LocalDate.now()).getYears() + " anos";

        exibir(cliente.getNome(), texto, idade, null);
    }
}
