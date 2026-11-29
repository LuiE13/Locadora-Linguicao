package Controle;

import DAO.LocacaoDAO;
import Modelo.Cliente;
import Modelo.FiltroLocacao;
import Modelo.Locacao;
import Modelo.Periodo;
import Modelo.Veiculo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class LocacaoControle {

    public static final List<String> METODOS = List.of("CREDITO", "DEBITO", "PIX");

    private final LocacaoDAO dao = new LocacaoDAO();

    public ArrayList<Locacao> listar(FiltroLocacao filtro) throws SQLException {
        return dao.buscar(filtro);
    }

    /** Quantos dias a locação tem (o dia de início e o de fim contam). */
    public static long dias(Periodo periodo) {
        return ChronoUnit.DAYS.between(periodo.inicio(), periodo.fim()) + 1;
    }

    /** Preço = valor da diária do veículo x número de dias. */
    public static double calcularPreco(Veiculo veiculo, Periodo periodo) {
        return veiculo.getValor() * dias(periodo);
    }

    /**
     * Regras do período que não dependem de veículo (nem de banco).
     * @throws IllegalArgumentException com a mensagem para mostrar à pessoa
     */
    public static void validarDatas(Periodo periodo) {
        if (periodo == null || periodo.inicio() == null || periodo.fim() == null) {
            throw new IllegalArgumentException("Informe a data de início e a data final.");
        }
        if (periodo.inicio().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A data de início não pode ser no passado.");
        }
        if (periodo.fim().isBefore(periodo.inicio())) {
            throw new IllegalArgumentException("A data final não pode ser antes da data de início.");
        }
    }

    /**
     * As regras das datas + este veículo estar livre no período.
     * @throws IllegalArgumentException com a mensagem para mostrar à pessoa
     */
    public void validarPeriodo(Veiculo veiculo, Periodo periodo) throws SQLException {
        validarDatas(periodo);
        if (!dao.veiculoDisponivel(veiculo.getPlaca(), periodo.inicio(), periodo.fim())) {
            throw new IllegalArgumentException("Este veículo já está alugado em parte desse período.");
        }
    }

    /**
     * Cria e salva a locação.
     * @throws IllegalArgumentException regra de negócio violada (mensagem pronta para a tela)
     * @throws SQLException erro do banco
     */
    public Locacao alugar(Veiculo veiculo, Cliente cliente, Periodo periodo, String metodoPag) throws SQLException {
        if (veiculo == null || cliente == null) {
            throw new IllegalArgumentException("Veículo e cliente são obrigatórios.");
        }
        if (metodoPag == null || !METODOS.contains(metodoPag)) {
            throw new IllegalArgumentException("Forma de pagamento inválida.");
        }
        validarPeriodo(veiculo, periodo);

        LocalDate hoje = LocalDate.now();
        boolean ativa = !hoje.isBefore(periodo.inicio()) && !hoje.isAfter(periodo.fim());

        Locacao locacao = new Locacao(periodo.inicio(), periodo.fim(), veiculo, cliente, ativa);
        locacao.setPreco(calcularPreco(veiculo, periodo));
        locacao.setMetodoPag(metodoPag);
        dao.inserir(locacao);
        return locacao;
    }
}
