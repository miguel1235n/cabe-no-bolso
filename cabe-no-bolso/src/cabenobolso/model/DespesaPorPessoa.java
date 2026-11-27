package cabenobolso.model;

import java.util.Collection;
import java.util.Map;

/**
 * Despesa cobrada por pessoa: o valor informado é o valor unitário, pago
 * por cada participante selecionado.
 */
public class DespesaPorPessoa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaPorPessoa(int id, String descricao, long valor, Collection<Integer> codigos,
                            boolean essencial, int prioridade) throws ValidacaoException {
        super(id, descricao, valor, codigos, essencial, prioridade);
    }

    @Override
    public TipoDespesa getTipo() {
        return TipoDespesa.POR_PESSOA;
    }

    @Override
    public Map<Integer, Long> ratear() {
        Map<Integer, Long> resultado = novoMapa();
        for (int codigo : codigosOrdenados()) {
            resultado.put(codigo, getValor());
        }
        return resultado;
    }
}
