package DAO;

import Modelo.Carro;
import Modelo.FiltroVeiculo;
import Modelo.Moto;
import Modelo.Veiculo;


import java.sql.*;

import java.time.LocalDate;
import java.util.ArrayList;

public class VeiculoDAO {

    public void inserir(Veiculo v) throws SQLException {
        String sql = "INSERT INTO Veiculos (placa, ano, montadora, localizacao, modelo, cor, motorizacao, descricao, categoria, valor, motoCarro, passageiros) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,v.getPlaca());
            ps.setString(2,v.getAno());
            ps.setString(3,v.getMontadora());
            ps.setString(4,v.getLocalizacao());
            ps.setString(5,v.getModelo());
            ps.setString(6,v.getCor());
            ps.setString(7,v.getMotorizacao());
            ps.setString(8,v.getDescricao());
            ps.setString(9,v.getCategoria());
            ps.setDouble(10,v.getValor());
            ps.setString(11, (v instanceof Carro) ? "CARRO" : "MOTO");

            if (v instanceof Carro carro) {
                ps.setInt(12, carro.getPassageiros());
            } else {
                ps.setNull(12, Types.INTEGER);
            }

            ps.executeUpdate();
        }
    }

    private Veiculo montarVeiculo(ResultSet resultSet) throws SQLException {
        Veiculo veiculo;
        if (resultSet.getString("motoCarro").equals("CARRO")){
            veiculo = new Carro(
                    resultSet.getDouble("valor"),
                    resultSet.getString("placa"),
                    resultSet.getString("montadora"),
                    resultSet.getString("ano"),
                    resultSet.getString("localizacao"),
                    resultSet.getString("modelo"),
                    resultSet.getString("cor"),
                    resultSet.getString("motorizacao"),
                    resultSet.getString("descricao"),
                    resultSet.getString("categoria"),
                    resultSet.getInt("passageiros")
            );
        }else{
            veiculo = new Moto(
                    resultSet.getDouble("valor"),
                    resultSet.getString("placa"),
                    resultSet.getString("montadora"),
                    resultSet.getString("ano"),
                    resultSet.getString("localizacao"),
                    resultSet.getString("modelo"),
                    resultSet.getString("cor"),
                    resultSet.getString("motorizacao"),
                    resultSet.getString("descricao"),
                    resultSet.getString("categoria")
            );
        }
        return veiculo;
    }

    public Veiculo lerVeiculo(String placa) throws SQLException{
        String sql = "SELECT * FROM Veiculos WHERE placa = ?";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, placa);
            ResultSet resultSet = ps.executeQuery();
            if(resultSet.next()){
                return montarVeiculo(resultSet);
            }

        }
        return null;
    }

    public boolean deletar(String placa) throws SQLException{
        String sql = "DELETE FROM Veiculos WHERE placa = ?";

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, placa);
            return ps.executeUpdate()>0;
        }
    }

    public ArrayList<Veiculo> disponiveis(LocalDate dataInicio, LocalDate dataFinal)throws SQLException{ String sql = """
            SELECT * FROM Veiculos
            WHERE placa NOT IN (
                SELECT placa FROM Locacoes
                WHERE dataInicio <= ? AND dataFinal >= ?
            )
            ORDER BY montadora, modelo
            """;
        ArrayList<Veiculo> veiculos = new ArrayList<>();
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dataFinal.toString());    // starts on or before the NEW end...
            ps.setString(2, dataInicio.toString());   // ...and ends on or after the NEW start

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    veiculos.add(montarVeiculo(resultSet));
                }
            }
            return veiculos;
        }
    }

    public ArrayList<Veiculo> buscar(FiltroVeiculo filtro) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM Veiculos WHERE 1=1");
        ArrayList<Object> valores = new ArrayList<>();

        // As condições são escritas aqui, no código. Só os VALORES vêm do usuário.
        adicionarCondicao(sql, valores, "motoCarro = ? COLLATE NOCASE", filtro.getMotoCarro());
        adicionarCondicao(sql, valores, "ano = ? COLLATE NOCASE", filtro.getAno());
        adicionarCondicao(sql, valores, "montadora = ? COLLATE NOCASE", filtro.getMontadora());
        adicionarCondicao(sql, valores, "localizacao = ? COLLATE NOCASE", filtro.getLocalizacao());
        adicionarCondicao(sql, valores, "modelo = ? COLLATE NOCASE", filtro.getModelo());
        adicionarCondicao(sql, valores, "cor = ? COLLATE NOCASE", filtro.getCor());
        adicionarCondicao(sql, valores, "motorizacao = ? COLLATE NOCASE", filtro.getMotorizacao());
        adicionarCondicao(sql, valores, "categoria = ? COLLATE NOCASE", filtro.getCategoria());
        adicionarCondicao(sql, valores, "valor >= ?", filtro.getValorMin());
        adicionarCondicao(sql, valores, "valor <= ?", filtro.getValorMax());
        adicionarCondicao(sql, valores, "passageiros >= ?", filtro.getPassageirosMin());

        sql.append(" ORDER BY montadora, modelo");

        ArrayList<Veiculo> encontrados = new ArrayList<>();
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < valores.size(); i++) {
                ps.setObject(i + 1, valores.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    encontrados.add(montarVeiculo(rs));
                }
            }
        }
        return encontrados;
    }

    private void adicionarCondicao(StringBuilder sql, ArrayList<Object> valores,
                                   String condicao, Object valor) {
        if (valor == null) {
            return;
        }
        if (valor instanceof String texto) {
            if (texto.isBlank()) {
                return;
            }
            valor = texto.trim();
        }
        sql.append(" AND ").append(condicao);
        valores.add(valor);
    }
}
