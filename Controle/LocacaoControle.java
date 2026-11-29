package Controle;

import DAO.LocacaoDAO;
import Modelo.FiltroLocacao;
import Modelo.Locacao;

import java.sql.SQLException;
import java.util.ArrayList;

public class LocacaoControle {

    private final LocacaoDAO dao = new LocacaoDAO();

    public ArrayList<Locacao> listar(FiltroLocacao filtro) throws SQLException {
        return dao.buscar(filtro);
    }
}
