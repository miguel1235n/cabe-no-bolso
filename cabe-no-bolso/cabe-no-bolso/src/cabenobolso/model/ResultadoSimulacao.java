package cabenobolso.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Resultado do simulador de alternativas (o planejamento original não é alterado). */
public class ResultadoSimulacao {

    private final boolean viavel;
    private final List<Despesa> mantidas;
    private final List<Despesa> retiradas;
    private final Map<Integer, Long> totaisNovos;     // código -> centavos
    private final Map<Integer, Long> excessosEssenciais; // código -> centavos (só se inviável)
    private final long custoTotal;
    private final int prioridadeTotal;

    ResultadoSimulacao(boolean viavel, List<Despesa> mantidas, List<Despesa> retiradas,
                       Map<Integer, Long> totaisNovos, Map<Integer, Long> excessosEssenciais,
                       long custoTotal, int prioridadeTotal) {
        this.viavel = viavel;
        this.mantidas = Collections.unmodifiableList(mantidas);
        this.retiradas = Collections.unmodifiableList(retiradas);
        this.totaisNovos = Collections.unmodifiableMap(totaisNovos);
        this.excessosEssenciais = Collections.unmodifiableMap(excessosEssenciais);
        this.custoTotal = custoTotal;
        this.prioridadeTotal = prioridadeTotal;
    }

    public boolean isViavel() {
        return viavel;
    }

    public List<Despesa> getMantidas() {
        return mantidas;
    }

    public List<Despesa> getRetiradas() {
        return retiradas;
    }

    public Map<Integer, Long> getTotaisNovos() {
        return totaisNovos;
    }

    public Map<Integer, Long> getExcessosEssenciais() {
        return excessosEssenciais;
    }

    public long getCustoTotal() {
        return custoTotal;
    }

    public int getPrioridadeTotal() {
        return prioridadeTotal;
    }
}
