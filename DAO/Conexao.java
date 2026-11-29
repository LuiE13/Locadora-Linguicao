package DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {
    static String URL = "jdbc:sqlite:locadora.db";
    public static Connection conecta() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }
    public static void criarTabelas() throws SQLException{
        try (Connection conn = conecta();
             Statement st = conn.createStatement()) {
            String criaClientes = """
                    CREATE TABLE IF NOT EXISTS Clientes (
                        cnh TEXT NOT NULL PRIMARY KEY,
                        nome TEXT NOT NULL,
                        dataNasc TEXT NOT NULL
                        );
                    """;
            String criaVeiculos = """
                    CREATE TABLE IF NOT EXISTS Veiculos (
                        placa TEXT NOT NULL PRIMARY KEY,
                        ano TEXT NOT NULL ,
                        montadora TEXT NOT NULL,
                        localizacao TEXT NOT NULL,
                        modelo TEXT NOT NULL,
                        cor TEXT NOT NULL,
                        motorizacao TEXT NOT NULL,
                        descricao TEXT,
                        categoria TEXT NOT NULL,
                        motoCarro TEXT CHECK (motoCarro IN ('CARRO', 'MOTO')) NOT NULL,
                        valor REAL,
                        passageiros INTEGER
                        );
                    """;
            String criaLocacoes = """
                    CREATE TABLE IF NOT EXISTS Locacoes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        dataInicio TEXT NOT NULL,
                        dataFinal TEXT NOT NULL,
                        ativa INTEGER NOT NULL DEFAULT 0 CHECK (ativa IN (0, 1)),
                        cnh TEXT NOT NULL,
                        placa TEXT NOT NULL,
                        preco REAL,
                        metodoPag TEXT NOT NULL CHECK (metodoPag IN ('CREDITO', 'DEBITO', 'PIX')),
                        FOREIGN KEY (placa) REFERENCES Veiculos(placa),
                        FOREIGN KEY (cnh) REFERENCES Clientes(cnh)
                        );
                    """;

            st.execute(criaClientes);
            st.execute(criaVeiculos);
            st.execute(criaLocacoes);

        }
    }
}
