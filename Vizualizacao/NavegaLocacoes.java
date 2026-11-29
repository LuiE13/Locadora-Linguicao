package Vizualizacao;

import Controle.LocacaoControle;
import DAO.Conexao;
import Modelo.FiltroLocacao;
import Modelo.Locacao;

import java.util.List;

/** Navega pelas locações de uma lista. */
public class NavegaLocacoes extends NavegaLista<Locacao> {

    public NavegaLocacoes(List<Locacao> locacoes) {
        super("Locações", locacoes, new LocacaoCard());
    }

    public static void mostrar() {
        lancar(() -> {
            Conexao.criarTabelas();
            return new NavegaLocacoes(new LocacaoControle().listar(new FiltroLocacao()));
        });
    }
}
