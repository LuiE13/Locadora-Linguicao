package Controle;

import DAO.VeiculoDAO;
import Modelo.Carro;
import Modelo.FiltroVeiculo;
import Modelo.Moto;
import Modelo.Veiculo;

import java.sql.SQLException;
import java.util.ArrayList;

public class VeiculoControle {
    private final VeiculoDAO dao = new VeiculoDAO();

    // Com o filtro vazio devolve todos os veículos
    public ArrayList<Veiculo> listar(FiltroVeiculo filtro) throws SQLException {
        return dao.buscar(filtro);
    }
}
