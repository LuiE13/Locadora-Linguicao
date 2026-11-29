package Controle;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Converte datas entre o texto que a pessoa digita (dd/mm/aaaa) e LocalDate. */
public class Datas {

    // STRICT: 31/02/2026 é rejeitada em vez de virar 03/03
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static LocalDate ler(String texto) {
        try {
            return LocalDate.parse(texto == null ? "" : texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida: \"" + texto + "\". Use dd/mm/aaaa (ex.: 05/12/2026).");
        }
    }

    public static String formatar(LocalDate data) {
        return data == null ? "--" : data.format(FORMATO);
    }
}
