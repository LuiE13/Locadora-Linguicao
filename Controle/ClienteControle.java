package Controle;

import DAO.ClienteDAO;
import Modelo.Cliente;

import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteControle {

    private final ClienteDAO dao = new ClienteDAO();

    public ArrayList<Cliente> listar() throws SQLException {
        return dao.listarClientes();
    }
}
