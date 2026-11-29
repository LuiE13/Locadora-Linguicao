package DAO;

import Modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ClienteDAO {
    public void inserir(Cliente c) throws SQLException {
        String sql = "INSERT INTO Clientes (cnh, nome, dataNasc) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getCnh());
            ps.setString(2, c.getNome());
            ps.setString(3, c.getDataNasc().toString());
            ps.executeUpdate();
        }
    }

    public Cliente lerCliente(String cnh) throws SQLException{
        String sql = "SELECT * FROM Clientes WHERE cnh = ?";
        Cliente cliente;
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cnh);
            ResultSet resultSet = ps.executeQuery();
            if(resultSet.next()){
                cliente = new Cliente(resultSet.getString("cnh"),
                        resultSet.getString("nome"),
                        LocalDate.parse(resultSet.getString("dataNasc")));
                return cliente;
            }

        }
        return null;
    }

    public ArrayList<Cliente> listarClientes() throws SQLException{
        String sql = "SELECT * FROM Clientes";
        ArrayList<Cliente> clientes = new ArrayList<>();
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ResultSet resultSet = ps.executeQuery();
            while(resultSet.next()){
                clientes.add(new Cliente(resultSet.getString("cnh"),
                        resultSet.getString("nome"),
                        LocalDate.parse(resultSet.getString("dataNasc"))));
            }
            return clientes;
        }
    }

    public boolean deletar(String cnh) throws SQLException{
        String sql = "DELETE FROM Clientes WHERE cnh = ?";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cnh);
            return ps.executeUpdate()>0;
        }
    }
}
