package Vizualizacao;

import Controle.VeiculoControle;
import DAO.Conexao;
import Modelo.FiltroVeiculo;
import Modelo.Veiculo;

import java.util.List;

/** Navega pelos veículos de uma lista. */
public class NavegaVeiculos extends NavegaLista<Veiculo> {

    public NavegaVeiculos(List<Veiculo> veiculos) {
        super("Veículos", veiculos, new VeiculoCard());
    }

    public static void mostrar() {
        lancar(() -> {
            Conexao.criarTabelas();
            return new NavegaVeiculos(new VeiculoControle().listar(new FiltroVeiculo()));
        });
    }
}
