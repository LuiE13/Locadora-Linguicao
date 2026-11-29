package Vizualizacao;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Guarda uma lista e a posição atual dentro dela (o "cursor" que o NavegaFilmes
 * pegava emprestado do ResultSet). Não conhece telas nem banco de dados.
 * O <T> significa "de qualquer tipo": Navegador<Veiculo>, Navegador<Locacao>...
 */
public class Navegador<T> {

    private List<T> itens;
    private int posicao = 0;   // começa em 0 (o primeiro item)

    public Navegador(List<T> itens) {
        this.itens = new ArrayList<>(itens);   // cópia: mudar a lista original não mexe na tela
    }

    public boolean vazio() {
        return itens.isEmpty();
    }

    public int total() {
        return itens.size();
    }

    public int posicao() {
        return posicao;
    }

    public T atual() {
        return vazio() ? null : itens.get(posicao);
    }

    public boolean temAnterior() {
        return posicao > 0;
    }

    public boolean temProximo() {
        return posicao < itens.size() - 1;
    }

    public void primeiro() {
        posicao = 0;
    }

    public void ultimo() {
        posicao = Math.max(0, itens.size() - 1);
    }

    public void anterior() {
        avancar(-1);
    }

    public void proximo() {
        avancar(1);
    }

    // Anda n itens (negativo = volta), sem passar do primeiro nem do último
    public void avancar(int n) {
        int destino = posicao + n;
        posicao = Math.max(0, Math.min(destino, itens.size() - 1));
        if (itens.isEmpty()) {
            posicao = 0;
        }
    }

    /** Troca a lista (ex.: depois de cadastrar algo). A posição fica dentro dos limites. */
    public void substituir(List<T> novos) {
        this.itens = new ArrayList<>(novos);
        posicao = Math.max(0, Math.min(posicao, itens.size() - 1));
    }

    /** Vai para o primeiro item que satisfaz a condição. Devolve false (e não anda) se não achar. */
    public boolean irPara(Predicate<T> condicao) {
        for (int i = 0; i < itens.size(); i++) {
            if (condicao.test(itens.get(i))) {
                posicao = i;
                return true;
            }
        }
        return false;
    }
}
