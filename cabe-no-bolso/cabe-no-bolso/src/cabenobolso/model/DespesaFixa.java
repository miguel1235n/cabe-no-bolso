package cabenobolso.model;

import java.util.Collection;
import java.util.Map;

/**
 * Despesa de valor fixo: o valor informado é dividido entre os selecionados.
 * Os centavos que sobram vão um a um para os participantes de menor código.
 */
public class DespesaFixa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaFixa(int id, String descricao, long valor, Collection<Integer> codigos,
                       boolean essencial, int prioridade) throws ValidacaoException {
        super(id, descricao, valor, codigos, essencial, prioridade);
    }

    @Override
    public TipoDespesa getTipo() {
        return TipoDespesa.FIXA;
    }

    @Override
    public Map<Integer, Long> ratear() {
        Map<Integer, Long> resultado = novoMapa();
        int quantidade = codigosOrdenados().size();
        long base = getValor() / quantidade;
        long resto = getValor() % quantidade;
        int posicao = 0;
        for (int codigo : codigosOrdenados()) {
            resultado.put(codigo, base + (posicao < resto ? 1 : 0));
            posicao++;
        }
        return resultado;
    }
}
