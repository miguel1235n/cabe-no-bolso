package cabenobolso.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Despesa do passeio (classe abstrata). Cada subclasse define como o valor
 * informado é distribuído entre os participantes selecionados.
 *
 * O objeto é imutável: para editar uma despesa, o Planejamento cria outra
 * com o mesmo id e a substitui, o que permite validar tudo antes de alterar
 * qualquer dado.
 */
public abstract class Despesa implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String descricao;
    private final long valor; // valor informado, em centavos
    private final TreeSet<Integer> participantes; // códigos, em ordem crescente
    private final boolean essencial;
    private final int prioridade; // só usada quando a despesa é opcional

    protected Despesa(int id, String descricao, long valor, Collection<Integer> codigos,
                      boolean essencial, int prioridade) throws ValidacaoException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ValidacaoException("A descrição da despesa não pode ficar vazia.");
        }
        if (valor <= 0) {
            throw new ValidacaoException("O valor da despesa deve ser maior que zero.");
        }
        if (codigos == null || codigos.isEmpty()) {
            throw new ValidacaoException("A despesa precisa ter pelo menos um participante.");
        }
        TreeSet<Integer> selecionados = new TreeSet<>(codigos);
        if (selecionados.size() != codigos.size()) {
            throw new ValidacaoException("Um participante não pode aparecer duas vezes na mesma despesa.");
        }
        if (!essencial && prioridade < 1) {
            throw new ValidacaoException("Despesa opcional precisa de prioridade inteira maior que zero.");
        }
        this.id = id;
        this.descricao = descricao.trim();
        this.valor = valor;
        this.participantes = selecionados;
        this.essencial = essencial;
        this.prioridade = essencial ? 0 : prioridade;
    }

    /** Tipo da despesa (fixa ou por pessoa). */
    public abstract TipoDespesa getTipo();

    /**
     * Quanto cada participante selecionado paga, em centavos, com as chaves
     * (códigos) em ordem crescente. Cada subclasse sobrescreve este cálculo.
     */
    public abstract Map<Integer, Long> ratear();

    /** Soma do que todos os participantes pagam nesta despesa. */
    public long custoTotal() {
        long soma = 0;
        for (long parte : ratear().values()) {
            soma += parte;
        }
        return soma;
    }

    /** Cria o mapa de saída ordenado por código, usado pelas subclasses. */
    protected Map<Integer, Long> novoMapa() {
        return new TreeMap<>();
    }

    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public long getValor() {
        return valor;
    }

    public Set<Integer> getParticipantes() {
        return Collections.unmodifiableSet(participantes);
    }

    protected TreeSet<Integer> codigosOrdenados() {
        return participantes;
    }

    public boolean isEssencial() {
        return essencial;
    }

    public int getPrioridade() {
        return prioridade;
    }

    @Override
    public String toString() {
        return descricao + " (" + getTipo() + ", " + Dinheiro.formatar(valor) + ")";
    }
}
