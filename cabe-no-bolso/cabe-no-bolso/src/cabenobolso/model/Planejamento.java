package cabenobolso.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Raiz do modelo: guarda os participantes e as despesas de um passeio e
 * garante a consistência entre eles.
 *
 * Escolha das coleções:
 * - participantes: TreeMap&lt;Integer, Participante&gt;, porque o código é a
 *   chave única (rejeita duplicados em O(log n)) e a ordem crescente de
 *   código é a mesma exigida na distribuição dos centavos.
 * - despesas: ArrayList&lt;Despesa&gt;, porque a ordem de inclusão é a ordem
 *   de exibição e o acesso por posição é usado na edição.
 *
 * Toda operação valida antes de alterar; se lançar ValidacaoException, o
 * estado anterior permanece intacto.
 */
public class Planejamento implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private final TreeMap<Integer, Participante> participantes = new TreeMap<>();
    private final List<Despesa> despesas = new ArrayList<>();
    private int proximoIdDespesa = 1;

    public Planejamento() {
        this("Novo planejamento");
    }

    public Planejamento(String nome) {
        this.nome = nome;
    }

    // ---------------------------------------------------------------- participantes

    public Participante cadastrarParticipante(int codigo, String nome, long orcamento)
            throws ValidacaoException {
        if (participantes.containsKey(codigo)) {
            throw new ValidacaoException("Já existe um participante com o código " + codigo + ".");
        }
        Participante novo = new Participante(codigo, nome, orcamento); // valida
        participantes.put(codigo, novo);
        return novo;
    }

    public void alterarParticipante(int codigo, String novoNome, long novoOrcamento)
            throws ValidacaoException {
        Participante p = buscarParticipante(codigo);
        Participante.validarNome(novoNome);
        Participante.validarOrcamento(novoOrcamento);
        p.setNome(novoNome);
        p.setOrcamento(novoOrcamento);
    }

    public void removerParticipante(int codigo) throws ValidacaoException {
        Participante p = buscarParticipante(codigo);
        for (Despesa d : despesas) {
            if (d.getParticipantes().contains(codigo)) {
                throw new ValidacaoException("Não é possível excluir " + p.getNome()
                        + ", que participa da despesa \"" + d.getDescricao() + "\".");
            }
        }
        participantes.remove(codigo);
    }

    public Participante buscarParticipante(int codigo) throws ValidacaoException {
        Participante p = participantes.get(codigo);
        if (p == null) {
            throw new ValidacaoException("Não existe participante com o código " + codigo + ".");
        }
        return p;
    }

    public List<Participante> getParticipantes() {
        return Collections.unmodifiableList(new ArrayList<>(participantes.values()));
    }

    // -------------------------------------------------------------------- despesas

    public Despesa incluirDespesa(TipoDespesa tipo, String descricao, long valor,
                                  Collection<Integer> codigos, boolean essencial, int prioridade)
            throws ValidacaoException {
        Despesa nova = criarDespesa(proximoIdDespesa, tipo, descricao, valor, codigos, essencial, prioridade);
        despesas.add(nova);
        proximoIdDespesa++;
        return nova;
    }

    public Despesa editarDespesa(int id, TipoDespesa tipo, String descricao, long valor,
                                 Collection<Integer> codigos, boolean essencial, int prioridade)
            throws ValidacaoException {
        int posicao = posicaoDaDespesa(id);
        Despesa nova = criarDespesa(id, tipo, descricao, valor, codigos, essencial, prioridade);
        despesas.set(posicao, nova);
        return nova;
    }

    public void excluirDespesa(int id) throws ValidacaoException {
        despesas.remove(posicaoDaDespesa(id));
    }

    public List<Despesa> getDespesas() {
        return Collections.unmodifiableList(despesas);
    }

    private int posicaoDaDespesa(int id) throws ValidacaoException {
        for (int i = 0; i < despesas.size(); i++) {
            if (despesas.get(i).getId() == id) {
                return i;
            }
        }
        throw new ValidacaoException("Não existe despesa com o identificador " + id + ".");
    }

    /** Fábrica: devolve a subclasse certa, referenciada como tipo abstrato. */
    private Despesa criarDespesa(int id, TipoDespesa tipo, String descricao, long valor,
                                 Collection<Integer> codigos, boolean essencial, int prioridade)
            throws ValidacaoException {
        if (tipo == null) {
            throw new ValidacaoException("Escolha o tipo da despesa.");
        }
        if (codigos != null) {
            for (int codigo : codigos) {
                if (!participantes.containsKey(codigo)) {
                    throw new ValidacaoException("O participante de código " + codigo + " não está cadastrado.");
                }
            }
        }
        if (tipo == TipoDespesa.FIXA) {
            return new DespesaFixa(id, descricao, valor, codigos, essencial, prioridade);
        }
        return new DespesaPorPessoa(id, descricao, valor, codigos, essencial, prioridade);
    }

    // --------------------------------------------------------------------- resumo

    /** Recalcula tudo a partir do estado atual (nada fica guardado em cache). */
    public Resumo gerarResumo() {
        List<Resumo.Linha> linhas = new ArrayList<>();
        long custoTotal = 0;
        for (Despesa d : despesas) {
            custoTotal += d.custoTotal(); // polimorfismo: cada subclasse rateia do seu jeito
        }
        for (Participante p : participantes.values()) {
            Map<Integer, Long> porDespesa = new TreeMap<>();
            long total = 0;
            for (Despesa d : despesas) {
                Long parte = d.ratear().get(p.getCodigo());
                long valor = parte == null ? 0 : parte;
                porDespesa.put(d.getId(), valor);
                total += valor;
            }
            linhas.add(new Resumo.Linha(p.getCodigo(), p.getNome(), p.getOrcamento(), total, porDespesa));
        }
        return new Resumo(new ArrayList<>(despesas), custoTotal, linhas);
    }

    /** Conferência usada depois de carregar um arquivo. */
    public void verificarIntegridade() throws ValidacaoException {
        int maiorId = 0;
        for (Despesa d : despesas) {
            maiorId = Math.max(maiorId, d.getId());
            for (int codigo : d.getParticipantes()) {
                if (!participantes.containsKey(codigo)) {
                    throw new ValidacaoException("A despesa \"" + d.getDescricao()
                            + "\" aponta para um participante inexistente (código " + codigo + ").");
                }
            }
        }
        if (proximoIdDespesa <= maiorId) {
            throw new ValidacaoException("Identificadores de despesa inconsistentes.");
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
