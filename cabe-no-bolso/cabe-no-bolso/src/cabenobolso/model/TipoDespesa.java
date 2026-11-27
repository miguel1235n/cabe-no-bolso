package cabenobolso.model;

/** Tipos de despesa aceitos pelo planejamento. */
public enum TipoDespesa {

    FIXA("Fixa"),
    POR_PESSOA("Por pessoa");

    private final String rotulo;

    TipoDespesa(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
