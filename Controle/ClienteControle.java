package Controle;

import DAO.ClienteDAO;
import Modelo.Cliente;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ClienteControle {

    // Rótulos do formulário de cadastro, na ordem em que criar() espera os valores
    public static final String[] CAMPOS = {"Nome:", "CNH (11 números):", "Data de nascimento (dd/mm/aaaa):"};

    private final ClienteDAO dao = new ClienteDAO();

    public ArrayList<Cliente> listar() throws SQLException {
        return dao.listarClientes();
    }

    /**
     * Transforma o que foi digitado (nome, CNH, nascimento) em um Cliente, conferindo cada campo.
     * @throws IllegalArgumentException com a mensagem para mostrar à pessoa
     */
    public Cliente criar(String[] v) {
        if (v == null || v.length != CAMPOS.length) {
            throw new IllegalArgumentException("Formulário incompleto.");
        }
        String nome = v[0].trim();
        String cnh = v[1].replaceAll("[\\s.-]", "");   // aceita "123 456.789-01"
        if (nome.length() < 2) {
            throw new IllegalArgumentException("Informe o nome completo.");
        }
        if (!cnh.matches("\\d{11}")) {
            throw new IllegalArgumentException("CNH inválida: use os 11 números da CNH.");
        }
        LocalDate nascimento = Datas.ler(v[2]);
        if (nascimento.isAfter(LocalDate.now().minusYears(18))) {
            throw new IllegalArgumentException("É preciso ter 18 anos ou mais para alugar.");
        }
        return new Cliente(cnh, nome, nascimento);   // ordem do construtor: cnh, nome, nascimento
    }

    public boolean jaCadastrado(String cnh) throws SQLException {
        return dao.lerCliente(cnh) != null;
    }

    /**
     * Cliente novo: salva. CNH que já existe: devolve o cliente que está no banco
     * (desde que a data de nascimento confira).
     * @throws IllegalArgumentException se a CNH já existe com outra data de nascimento
     */
    public Cliente cadastrarOuReconhecer(Cliente novo) throws SQLException {
        Cliente existente = dao.lerCliente(novo.getCnh());
        if (existente == null) {
            dao.inserir(novo);
            return novo;
        }
        if (!existente.getDataNasc().equals(novo.getDataNasc())) {
            throw new IllegalArgumentException("Esta CNH já está cadastrada com outra data de nascimento.");
        }
        return existente;
    }
}
