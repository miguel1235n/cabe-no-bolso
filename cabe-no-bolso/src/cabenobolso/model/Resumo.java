package cabenobolso.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Foto calculada do planejamento: despesas, custo total e situação de cada pessoa. */
public class Resumo {

    /** Situação de um participante em relação ao seu orçamento. */
    public static class Linha {
        private final int codigo;
        private final String nome;
        private final long orcamento;
        private final long total;
        private final Map<Integer, Long> porDespesa; // id da despesa -> centavos

        Linha(int codigo, String nome, long orcamento, long total, Map<Integer, Long> porDespesa) {
            this.codigo = codigo;
            this.nome = nome;
            this.orcamento = orcamento;
            this.total = total;
            this.porDespesa = porDespesa;
        }

        public int getCodigo() {
            return codigo;
        }

        public String getNome() {
            return nome;
        }

        public long getOrcamento() {
            return orcamento;
        }

        public long getTotal() {
            return total;
        }

        public long valorNaDespesa(int idDespesa) {
            Long v = porDespesa.get(idDespesa);
            return v == null ? 0 : v;
        }

        /** Total igual ao limite conta como dentro do orçamento. */
        public boolean dentroDoOrcamento() {
            return total <= orcamento;
        }

        public long excedente() {
            return Math.max(0, total - orcamento);
        }

        public String situacao() {
            return dentroDoOrcamento()
                    ? "Dentro do orçamento"
                    : "Excede em " + Dinheiro.formatar(excedente());
        }
    }

    private final List<Despesa> despesas;
    private final long custoTotal;
    private final List<Linha> participantes;

    Resumo(List<Despesa> despesas, long custoTotal, List<Linha> participantes) {
        this.despesas = Collections.unmodifiableList(despesas);
        this.custoTotal = custoTotal;
        this.participantes = Collections.unmodifiableList(participantes);
    }

    public List<Despesa> getDespesas() {
        return despesas;
    }

    public long getCustoTotal() {
        return custoTotal;
    }

    public List<Linha> getParticipantes() {
        return participantes;
    }

    public Linha doParticipante(int codigo) {
        for (Linha l : participantes) {
            if (l.getCodigo() == codigo) {
                return l;
            }
        }
        return null;
    }

    /** Versão em texto, usada nos testes e na comparação antes/depois. */
    public String toTexto() {
        StringBuilder sb = new StringBuilder();
        for (Despesa d : despesas) {
            sb.append(d.getId()).append('|').append(d.getDescricao()).append('|').append(d.getTipo())
                    .append('|').append(d.getValor()).append('|').append(d.getParticipantes())
                    .append('|').append(d.isEssencial()).append('|').append(d.getPrioridade()).append('\n');
        }
        for (Linha l : participantes) {
            sb.append(l.getCodigo()).append('|').append(l.getNome()).append('|').append(l.getOrcamento())
                    .append('|').append(l.getTotal()).append('\n');
        }
        sb.append("TOTAL|").append(custoTotal);
        return sb.toString();
    }
}
