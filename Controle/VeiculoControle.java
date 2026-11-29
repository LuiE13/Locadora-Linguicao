package Controle;

import DAO.VeiculoDAO;
import Modelo.Carro;
import Modelo.FiltroVeiculo;
import Modelo.Moto;
import Modelo.Periodo;
import Modelo.Veiculo;

import java.sql.SQLException;
import java.util.ArrayList;

public class VeiculoControle {

    // Rótulos do formulário de cadastro, na ordem em que criar() espera os valores
    public static final String[] CAMPOS_MOTO = {
            "Placa:", "Montadora:", "Modelo:", "Ano:", "Cor:", "Motorização:",
            "Categoria:", "Localização:", "Valor da diária:", "Descrição (opcional):"
    };
    public static final String[] CAMPOS_CARRO = {
            "Placa:", "Montadora:", "Modelo:", "Ano:", "Cor:", "Motorização:",
            "Categoria:", "Localização:", "Valor da diária:", "Descrição (opcional):", "Passageiros:"
    };

    private final VeiculoDAO dao = new VeiculoDAO();

    // Com o filtro vazio devolve todos os veículos
    public ArrayList<Veiculo> listar(FiltroVeiculo filtro) throws SQLException {
        return dao.buscar(filtro);
    }

    /** Só os veículos livres em todo o período. */
    public ArrayList<Veiculo> disponiveis(Periodo periodo) throws SQLException {
        return dao.disponiveis(periodo.inicio(), periodo.fim());
    }

    /**
     * Transforma o que foi digitado (na ordem de CAMPOS_CARRO / CAMPOS_MOTO) em um veículo,
     * conferindo cada campo.
     * @throws IllegalArgumentException com a mensagem para mostrar à pessoa
     */
    public Veiculo criar(boolean carro, String[] v) {
        String[] rotulos = carro ? CAMPOS_CARRO : CAMPOS_MOTO;
        if (v == null || v.length != rotulos.length) {
            throw new IllegalArgumentException("Formulário incompleto.");
        }
        for (int i = 0; i < rotulos.length; i++) {
            boolean opcional = i == 9;   // só a descrição pode ficar vazia
            if (!opcional && (v[i] == null || v[i].isBlank())) {
                throw new IllegalArgumentException("Preencha o campo " + rotulos[i].replace(":", "") + ".");
            }
        }

        String placa = v[0].trim().toUpperCase();
        String ano = v[3].trim();
        if (!ano.matches("\\d{4}")) {
            throw new IllegalArgumentException("Ano inválido: use 4 dígitos (ex.: 2022).");
        }

        double valor;
        try {
            valor = Double.parseDouble(v[8].trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor da diária inválido: use só números (ex.: 120,50).");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor da diária deve ser maior que zero.");
        }

        String descricao = v[9].isBlank() ? null : v[9].trim();

        if (carro) {
            int passageiros;
            try {
                passageiros = Integer.parseInt(v[10].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Passageiros inválido: use um número inteiro.");
            }
            if (passageiros < 1) {
                throw new IllegalArgumentException("O carro precisa ter pelo menos 1 passageiro.");
            }
            return new Carro(valor, placa, v[1].trim(), ano, v[7].trim(), v[2].trim(), v[4].trim(),
                    v[5].trim(), descricao, v[6].trim(), passageiros);
        }
        return new Moto(valor, placa, v[1].trim(), ano, v[7].trim(), v[2].trim(), v[4].trim(),
                v[5].trim(), descricao, v[6].trim());
    }

    /**
     * Salva o veículo.
     * @throws IllegalArgumentException se a placa já existe
     */
    public void cadastrar(Veiculo veiculo) throws SQLException {
        if (dao.lerVeiculo(veiculo.getPlaca()) != null) {
            throw new IllegalArgumentException("Já existe um veículo com a placa " + veiculo.getPlaca() + ".");
        }
        dao.inserir(veiculo);
    }
}
