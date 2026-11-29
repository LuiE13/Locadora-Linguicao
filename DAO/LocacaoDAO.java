package DAO;

import Modelo.Locacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class LocacaoDAO {
    public void inserir(Locacao locacao) throws SQLException {
        String sql = "INSERT INTO Locacoes (dataInicio, dataFinal, ativa, cnh, placa, preco, metodoPag) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, locacao.getDataInicio().toString());
            ps.setString(2, locacao.getDataFinal().toString());
            ps.setInt(3, locacao.isAtiva()?1:0);
            ps.setString(4, locacao.getCliente().getCnh());
            ps.setString(5, locacao.getVeiculo().getPlaca());
            ps.setDouble(6, locacao.getPreco());
            ps.setString(7, locacao.getMetodoPag());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if(rs.next()){
                locacao.setId(rs.getInt("id"));
            }
        }
    }
    private Locacao montarLocacao(ResultSet rs) throws SQLException {
        Locacao locacao = new Locacao(
                rs.getInt("id"),
                LocalDate.parse(rs.getString("dataInicio")),
                LocalDate.parse(rs.getString("dataFinal")),
                new VeiculoDAO().lerVeiculo(rs.getString("placa")),
                new ClienteDAO().lerCliente(rs.getString("cnh")),
                rs.getBoolean("ativa")
        );
        locacao.setMetodoPag(rs.getString("metodoPag"));
        locacao.setPreco(rs.getDouble("preco"));
        return locacao;
    }

    public Locacao lerLocacao(int id) throws SQLException{
        String sql = "SELECT * FROM Locacoes WHERE id = ?";
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet resultSet = ps.executeQuery();
            if(resultSet.next()){
                return montarLocacao(resultSet);
            }

        }
        return null;
    }


    public ArrayList<Locacao> listarLocacoes() throws SQLException{
        String sql = "SELECT * FROM Locacoes";
        ArrayList<Locacao> locacoes = new ArrayList<>();
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {


            ResultSet resultSet = ps.executeQuery();
            while(resultSet.next()){
                locacoes.add(montarLocacao(resultSet));
            }
            return locacoes;
        }
    }

    public boolean atualizaAtiva(int id, boolean ativa) throws SQLException{
        String sql = "UPDATE Locacoes SET ativa = ? WHERE id = ?";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(2, id);
            ps.setBoolean(1, ativa);
            return ps.executeUpdate()>0;
        }
    }

    public boolean deletar(int id) throws SQLException{
        String sql = "DELETE FROM Locacoes WHERE id = ?";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate()>0;
        }
    }
}
