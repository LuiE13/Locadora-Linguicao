package Vizualizacao;

import Controle.ClienteControle;
import DAO.Conexao;
import Modelo.Cliente;

import java.util.List;

/** Navega pelos clientes de uma lista. */
public class NavegaClientes extends NavegaLista<Cliente> {

    public NavegaClientes(List<Cliente> clientes) {
        super("Clientes", clientes, new ClienteCard());
    }

    public static void mostrar() {
        lancar(() -> {
            Conexao.criarTabelas();
            return new NavegaClientes(new ClienteControle().listar());
        });
    }
}
