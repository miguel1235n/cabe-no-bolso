package cabenobolso.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Objetivo extra: procura quais despesas opcionais manter para que todos
 * fiquem dentro do orçamento, mantendo sempre as essenciais.
 *
 * Algoritmo (busca exaustiva, exata):
 * 1. Soma o que cada pessoa paga nas despesas essenciais. Se alguém já
 *    estoura o orçamento só com elas, não há solução e o excesso é informado.
 * 2. Com até 10 opcionais existem no máximo 2^10 = 1024 subconjuntos. Cada
 *    subconjunto é representado por uma máscara de bits.
 * 3. Para cada subconjunto, soma o rateio dos opcionais escolhidos aos totais
 *    das essenciais. Se todos respeitam o orçamento, o subconjunto é viável.
 * 4. Entre os viáveis, guarda o de maior soma de prioridades. Em empate fica
 *    o primeiro encontrado (qualquer empate ótimo é aceito).
 *
 * O método só lê o planejamento; nada é alterado nele.
 */
public final class SimuladorAlternativas {

    public static final int MAXIMO_OPCIONAIS = 10;

    private SimuladorAlternativas() {
    }

    public static ResultadoSimulacao simular(Planejamento planejamento) throws ValidacaoException {
        List<Despesa> essenciais = new ArrayList<>();
        List<Despesa> opcionais = new ArrayList<>();
        for (Despesa d : planejamento.getDespesas()) {
            if (d.isEssencial()) {
                essenciais.add(d);
            } else {
                opcionais.add(d);
            }
        }
        if (opcionais.size() > MAXIMO_OPCIONAIS) {
            throw new ValidacaoException("O simulador aceita no máximo " + MAXIMO_OPCIONAIS
                    + " despesas opcionais; o planejamento tem " + opcionais.size() + ".");
        }

        Map<Integer, Long> orcamentos = new TreeMap<>();
        Map<Integer, Long> base = new TreeMap<>();
        for (Participante p : planejamento.getParticipantes()) {
            orcamentos.put(p.getCodigo(), p.getOrcamento());
            base.put(p.getCodigo(), 0L);
        }
        for (Despesa d : essenciais) {
            somar(base, d.ratear());
        }

        // Passo 1: as essenciais cabem?
        Map<Integer, Long> excessos = new TreeMap<>();
        for (Map.Entry<Integer, Long> e : base.entrySet()) {
            long falta = e.getValue() - orcamentos.get(e.getKey());
            if (falta > 0) {
                excessos.put(e.getKey(), falta);
            }
        }
        if (!excessos.isEmpty()) {
            return new ResultadoSimulacao(false, essenciais, opcionais, base, excessos,
                    somaTotais(base), 0);
        }

        // Passos 2 a 4: busca entre todos os subconjuntos de opcionais
        int n = opcionais.size();
        List<Map<Integer, Long>> rateios = new ArrayList<>();
        for (Despesa d : opcionais) {
            rateios.add(d.ratear());
        }
        int melhorMascara = 0;
        int melhorPrioridade = -1;
        for (int mascara = 0; mascara < (1 << n); mascara++) {
            Map<Integer, Long> totais = new TreeMap<>(base);
            int prioridade = 0;
            for (int i = 0; i < n; i++) {
                if ((mascara & (1 << i)) != 0) {
                    somar(totais, rateios.get(i));
                    prioridade += opcionais.get(i).getPrioridade();
                }
            }
            if (respeitaOrcamentos(totais, orcamentos) && prioridade > melhorPrioridade) {
                melhorPrioridade = prioridade;
                melhorMascara = mascara;
            }
        }

        List<Despesa> mantidas = new ArrayList<>(essenciais);
        List<Despesa> retiradas = new ArrayList<>();
        Map<Integer, Long> totaisFinais = new TreeMap<>(base);
        for (int i = 0; i < n; i++) {
            if ((melhorMascara & (1 << i)) != 0) {
                mantidas.add(opcionais.get(i));
                somar(totaisFinais, rateios.get(i));
            } else {
                retiradas.add(opcionais.get(i));
            }
        }
        return new ResultadoSimulacao(true, mantidas, retiradas, totaisFinais,
                new TreeMap<Integer, Long>(), somaTotais(totaisFinais), melhorPrioridade);
    }

    private static void somar(Map<Integer, Long> totais, Map<Integer, Long> parcela) {
        for (Map.Entry<Integer, Long> e : parcela.entrySet()) {
            totais.merge(e.getKey(), e.getValue(), Long::sum);
        }
    }

    private static boolean respeitaOrcamentos(Map<Integer, Long> totais, Map<Integer, Long> orcamentos) {
        for (Map.Entry<Integer, Long> e : totais.entrySet()) {
            if (e.getValue() > orcamentos.get(e.getKey())) {
                return false;
            }
        }
        return true;
    }

    private static long somaTotais(Map<Integer, Long> totais) {
        long soma = 0;
        for (long v : totais.values()) {
            soma += v;
        }
        return soma;
    }
}
