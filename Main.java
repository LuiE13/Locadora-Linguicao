
import Controle.TelasFlow;
import DAO.Conexao;
import Vizualizacao.Aviso;

import Vizualizacao.UIManagerClass;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
            //Aviso.informacao("Tabelas Iniciadas.");
        } catch (SQLException e) {
            Aviso.erro(e.getMessage());
        }
        PopularBanco.popula();
        new UIManagerClass();
        TelasFlow.iniciar();
    }
}