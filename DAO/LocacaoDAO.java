package DAO;

import Modelo.FiltroLocacao;
import Modelo.Locacao;
import Modelo.Veiculo;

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
                locacao.setId(rs.getInt(1));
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

    public ArrayList<Locacao> locacoesDoVeiculo(String placa) throws SQLException{
        String sql = "SELECT * FROM Locacoes WHERE placa = ? ORDER BY dataInicio";
        ArrayList<Locacao> locacoes = new ArrayList<>();
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,placa);
            ResultSet resultSet = ps.executeQuery();
            while(resultSet.next()){
                locacoes.add(montarLocacao(resultSet));
            }
            return locacoes;
        }


    }
    public ArrayList<Locacao> conflitos(String placa, LocalDate dataInicio, LocalDate dataFinal) throws SQLException{
        String sql = """
            SELECT * FROM Locacoes
            WHERE placa = ? AND dataInicio <= ? AND dataFinal >= ?
            ORDER BY dataInicio
            """;

        ArrayList<Locacao> locacoes = new ArrayList<>();
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,placa);
            ps.setString(2, dataFinal.toString());    // starts on or before the NEW end...
            ps.setString(3, dataInicio.toString());   // ...and ends on or after the NEW start

            try (ResultSet resultSet = ps.executeQuery()) {
                while (resultSet.next()) {
                    locacoes.add(montarLocacao(resultSet));
                }
            }
            return locacoes;
        }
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
    public boolean veiculoDisponivel(String placa, LocalDate dataInicio, LocalDate dataFinal) throws SQLException {
        return conflitos(placa, dataInicio, dataFinal).isEmpty();
    }
    // ---------- Filtro de locações ----------

    public ArrayList<Locacao> buscar(FiltroLocacao filtro) throws SQLException {
        ArrayList<Object> valores = new ArrayList<>();
        String sql = "SELECT * FROM Locacoes" + montarCondicoes(filtro, valores) + " ORDER BY dataInicio";

        ArrayList<Locacao> encontradas = new ArrayList<>();
        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencherParametros(ps, valores);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    encontradas.add(montarLocacao(rs));
                }
            }
        }
        return encontradas;
    }

    public double somaPrecos(FiltroLocacao filtro) throws SQLException {
        ArrayList<Object> valores = new ArrayList<>();
        // ROUND evita resultados como 0.30000000000000004; COALESCE troca o NULL (zero linhas) por 0
        String sql = "SELECT COALESCE(ROUND(SUM(preco), 2), 0) FROM Locacoes" + montarCondicoes(filtro, valores);

        try (Connection conn = Conexao.conecta();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencherParametros(ps, valores);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();   // um SUM sempre devolve exatamente uma linha
                return rs.getDouble(1);
            }
        }
    }

//    private String montarCondicoes(FiltroLocacao filtro, ArrayList<Object> valores) {
//        StringBuilder where = new StringBuilder(" WHERE 1=1");
//
//        adicionarCondicao(where, valores, "metodoPag = ? COLLATE NOCASE", filtro.getMetodoPag());
//        adicionarCondicao(where, valores, "cnh = ?", filtro.getCnh()); // <-- add this line
//
//        return where.toString();
//    }

    public double somaPrecos() throws SQLException {
        return somaPrecos(new FiltroLocacao());   // filtro vazio = todas as locações
    }

    // O ÚNICO lugar onde o filtro vira SQL: buscar e somaPrecos usam este mesmo método
    private String montarCondicoes(FiltroLocacao filtro, ArrayList<Object> valores) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");

        // Os nomes das colunas são escritos aqui, no código. Só os VALORES vêm do usuário.
        adicionarCondicao(where, valores, "metodoPag = ? COLLATE NOCASE", filtro.getMetodoPag());
        // Para criar outro filtro: um campo em FiltroLocacao + UMA linha aqui
        adicionarCondicao(where, valores, "cnh = ?", filtro.getCnh());

        return where.toString();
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

    private void preencherParametros(PreparedStatement ps, ArrayList<Object> valores) throws SQLException {
        for (int i = 0; i < valores.size(); i++) {
            ps.setObject(i + 1, valores.get(i));
        }
    }
}
