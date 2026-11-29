package Modelo;

import java.time.LocalDate;

/** Um período de datas (início e fim inclusos). É o "filtro de datas" que o cliente escolhe. */
public record Periodo(LocalDate inicio, LocalDate fim) {
}
