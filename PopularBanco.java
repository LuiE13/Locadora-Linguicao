import Controle.PrecoCalculo;
import DAO.ClienteDAO;
import DAO.Conexao;
import DAO.LocacaoDAO;
import DAO.VeiculoDAO;
import Modelo.Carro;
import Modelo.Cliente;
import Modelo.FiltroVeiculo;
import Modelo.Locacao;
import Modelo.Moto;
import Modelo.Veiculo;
import Vizualizacao.Aviso;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Enche o banco com dados de demonstração (para a apresentação).
 * Rode uma vez: se o banco já tiver veículos ou clientes, não mexe em nada.
 * Para começar do zero, apague o arquivo locadora.db e rode de novo.
 *
 * As datas das locações são calculadas a partir de HOJE, então sempre existem
 * locações passadas, em andamento e futuras, mesmo se a apresentação for outro dia.
 */
public class PopularBanco {

    private static final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final LocacaoDAO locacaoDAO = new LocacaoDAO();

    public static void popula() {
        try {


            if (!veiculoDAO.buscar(new FiltroVeiculo()).isEmpty() || !clienteDAO.listarClientes().isEmpty()) {
                Aviso.informacao("O banco já tem dados, então nada foi feito.\n"
                        + "Para começar do zero, apague o arquivo locadora.db e rode de novo.");
                return;
            }

            // ---------- Veículos: valor, placa, montadora, ano, localização, modelo, cor, motorização, descrição, categoria, [passageiros]
            List<Veiculo> veiculos = List.of(
                    new Carro(120.0, "ABC1D23", "Fiat", "2020", "SP", "Uno", "Branco", "1.0",
                            "Econômico e fácil de estacionar. Ótimo para o dia a dia na cidade.", "Popular", 5),
                    new Carro(100.0, "BCD2E34", "Fiat", "2021", "RJ", "Mobi", "Vermelho", "1.0",
                            "Compacto, ideal para quem roda só na cidade e quer gastar pouco.", "Popular", 4),
                    new Carro(150.0, "CDE3F45", "Chevrolet", "2022", "SP", "Onix", "Prata", "1.4",
                            "Hatch com central multimídia e ar-condicionado.", "Hatch", 5),
                    new Carro(160.0, "DEF4G56", "Hyundai", "2023", "MG", "HB20", "Cinza", "1.0",
                            "Turbo, econômico e com ótimo espaço interno para o porte.", "Hatch", 5),
                    new Carro(280.0, "EFG5H67", "Toyota", "2023", "SP", "Corolla", "Preto", "2.0",
                            "Sedã confortável para viagens longas. Câmbio automático, bancos de couro, "
                                    + "central multimídia com espelhamento de celular, sensores de estacionamento, "
                                    + "câmera de ré e porta-malas de 470 litros.", "Sedan", 5),
                    new Carro(260.0, "FGH6I78", "Jeep", "2022", "RJ", "Renegade", "Azul", "1.8",
                            "SUV robusto, ótimo para estrada e para o fim de semana.", "SUV", 5),
                    new Carro(90.0, "GHI7J89", "Volkswagen", "2019", "MG", "Gol", "Branco", "1.0",
                            null, "Popular", 5),   // sem descrição de propósito: mostra "Sem descrição."

                    new Moto(80.0, "HIJ8K90", "Honda", "2021", "SP", "CG 160", "Preta", "160cc",
                            "Moto urbana, fácil de pilotar e com baixo consumo. Acompanha capacete.", "Urbana"),
                    new Moto(110.0, "IJK9L01", "Yamaha", "2019", "RJ", "Fazer 250", "Azul", "250cc",
                            "Street de médio porte, ótima para o trânsito e para estradas curtas.", "Street"),
                    new Moto(60.0, "JKL0M12", "Honda", "2022", "MG", "Biz 125", "Vermelha", "125cc",
                            "Scooter prática, perfeita para entregas e deslocamentos rápidos.", "Scooter"),
                    new Moto(220.0, "KLM1N23", "Kawasaki", "2023", "SP", "Ninja 400", "Verde", "400cc",
                            "Esportiva de alto desempenho. Exige experiência.", "Esportiva"),
                    new Moto(200.0, "LMN2O34", "BMW", "2022", "SP", "G 310 GS", "Cinza", "310cc",
                            "Trail leve, boa para asfalto e estrada de terra.", "Trail")
            );
            for (Veiculo v : veiculos) {
                veiculoDAO.inserir(v);
            }

            // ---------- Clientes: cnh, nome, data de nascimento
            List<Cliente> clientes = List.of(
                    new Cliente("11111111111", "Maria da Silva", LocalDate.of(1990, 2, 1)),
                    new Cliente("22222222222", "João Pedro Oliveira", LocalDate.of(2001, 11, 30)),
                    new Cliente("33333333333", "Ana Beatriz Costa", LocalDate.of(1985, 7, 15)),
                    new Cliente("44444444444", "Carlos Eduardo Souza", LocalDate.of(1978, 3, 22)),
                    new Cliente("55555555555", "Beatriz Lima", LocalDate.of(1995, 9, 9)),
                    new Cliente("66666666666", "Diego Fernandes", LocalDate.of(1999, 12, 4))
            );
            for (Cliente c : clientes) {
                clienteDAO.inserir(c);
            }

            // ---------- Locações: veículo, cliente, começa em (dias a partir de hoje), termina em, pagamento
            // Para o mesmo veículo, os períodos não se sobrepõem.
            LocalDate hoje = LocalDate.now();
            Object[][] locacoes = {
                    {0, 0, -40, -35, "PIX"},       // Uno      passada
                    {0, 1,  -2,   3, "CREDITO"},   // Uno      em andamento
                    {7, 2, -10,  -8, "DEBITO"},    // CG 160   passada
                    {7, 3,   5,   9, "PIX"},       // CG 160   futura
                    {4, 4,  -1,   6, "CREDITO"},   // Corolla  em andamento
                    {5, 0,  10,  14, "PIX"},       // Renegade futura
                    {10, 5, -20, -18, "DEBITO"},   // Ninja    passada
                    {2, 2,   1,   4, "PIX"},       // Onix     futura
                    {8, 3,  -5,   0, "DEBITO"},    // Fazer    termina hoje
                    {3, 5, -60, -55, "CREDITO"},   // HB20     passada
            };
            for (Object[] l : locacoes) {
                Veiculo veiculo = veiculos.get((int) l[0]);
                Cliente cliente = clientes.get((int) l[1]);
                LocalDate inicio = hoje.plusDays((int) l[2]);
                LocalDate fim = hoje.plusDays((int) l[3]);

                boolean ativa = !hoje.isBefore(inicio) && !hoje.isAfter(fim);
                Locacao locacao = new Locacao(inicio, fim, veiculo, cliente, ativa);
                long dias = ChronoUnit.DAYS.between(inicio, fim) + 1;   // início e fim contam
                locacao.setPreco(PrecoCalculo.calcularPreco(veiculo.getValor() , dias,(String) l[4]));
                locacao.setMetodoPag((String) l[4]);
                locacaoDAO.inserir(locacao);
            }

            Aviso.informacao("Banco populado com sucesso!\n"
                    + veiculos.size() + " veículos, " + clientes.size() + " clientes e "
                    + locacoes.length + " locações.");

        } catch (SQLException e) {
            Aviso.erro("Erro ao popular o banco: " + e.getMessage());
        }
    }
}