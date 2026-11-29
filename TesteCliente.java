import DAO.ClienteDAO;
import DAO.Conexao;
import Modelo.Cliente;
import Vizualizacao.Aviso;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class TesteCliente {

    private static final StringBuilder relatorio = new StringBuilder();

    private static void verificar(String descricao, boolean passou) {
        relatorio.append(passou ? "OK       " : "FALHOU   ")
                .append(descricao)
                .append("\n");
    }

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();

            ClienteDAO dao = new ClienteDAO();
            String cnh = "TESTE-001";

            // Limpeza: remove sobra de uma execução anterior (pode devolver false, sem problema)
            dao.deletar(cnh);

            // 1. Inserir e ler
            dao.inserir(new Cliente(cnh, "Ana Souza", LocalDate.of(2000, 1, 31)));
            Cliente lido = dao.lerCliente(cnh);
            verificar("lerCliente encontra o cliente inserido", lido != null);
            if (lido != null) {
                verificar("nome salvo corretamente", "Ana Souza".equals(lido.getNome()));
                verificar("data salva e lida como LocalDate",
                        LocalDate.of(2000, 1, 31).equals(lido.getDataNasc()));
            }

            // 2. Listar
            ArrayList<Cliente> todos = dao.listarClientes();
            boolean achou = false;
            for (Cliente c : todos) {
                if (cnh.equals(c.getCnh())) {
                    achou = true;
                }
            }
            verificar("listarClientes contém o cliente", achou);

            // 3. CNH duplicada deve ser rejeitada pela chave primária
            boolean rejeitou = false;
            try {
                dao.inserir(new Cliente(cnh, "Outra Pessoa", LocalDate.of(1990, 5, 10)));
            } catch (SQLException e) {
                rejeitou = true;
            }
            verificar("cnh duplicada é rejeitada (chave primária)", rejeitou);

            // 4. Deletar
            verificar("deletar existente devolve true", dao.deletar(cnh));
            verificar("deletar inexistente devolve false", !dao.deletar(cnh));
            verificar("lerCliente devolve null depois de deletar", dao.lerCliente(cnh) == null);

            Aviso.informacao(relatorio.toString());

        } catch (SQLException e) {
            Aviso.erro("Erro inesperado: " + e.getMessage());
        }
    }
}
