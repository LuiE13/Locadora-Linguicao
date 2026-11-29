package Vizualizacao;

import Controle.Datas;
import Controle.LocacaoControle;
import Modelo.Periodo;

import java.sql.SQLException;

/**
 * Formulário de datas: usa o Formulario com dois campos de texto (início e fim em dd/mm/aaaa),
 * converte com Datas.ler e confere as regras. Se algo estiver errado, mostra o erro e abre o
 * formulário de novo com o que foi digitado. Devolve o Periodo, ou null se a pessoa cancelou.
 */
public class PedePeriodo {

    /** Uma conferência extra (ex.: "este veículo está livre?"). Lança IllegalArgumentException se não servir. */
    public interface Validador {
        void valida(Periodo periodo) throws SQLException;
    }

    public static Periodo mostrar(String titulo, Validador extra) {
        String[] rotulos = {"Data de início (dd/mm/aaaa):", "Data final (dd/mm/aaaa):"};
        boolean[] ehSenha = {false, false};
        String[] valores = null;   // na 1ª vez os campos vêm vazios

        while (true) {
            valores = Formulario.mostrar(titulo, rotulos, ehSenha, valores);
            if (valores == null) {
                return null;   // clicou em "←"
            }
            try {
                Periodo periodo = new Periodo(Datas.ler(valores[0]), Datas.ler(valores[1]));
                LocacaoControle.validarDatas(periodo);
                if (extra != null) {
                    extra.valida(periodo);
                }
                return periodo;
            } catch (IllegalArgumentException e) {
                Aviso.erro(e.getMessage());   // e o formulário reaparece preenchido
            } catch (SQLException e) {
                Aviso.erro(e.getMessage());
                return null;
            }
        }
    }
}
