package cabenobolso.model;

import java.util.Arrays;

/**
 * Dados fictícios usados na demonstração: o caso de referência da atividade
 * (passeio da turma) e um cenário próprio (dia de praia).
 */
public final class CasoReferencia {

    private CasoReferencia() {
    }

    /** Passeio da turma, seção 4 da proposta. Atividade e sobremesa são opcionais (prioridades 3 e 1). */
    public static Planejamento passeioDaTurma() {
        try {
            Planejamento p = new Planejamento("Passeio da turma");
            p.cadastrarParticipante(1, "Ana", 7000);
            p.cadastrarParticipante(2, "Bruno", 6000);
            p.cadastrarParticipante(3, "Carla", 7000);
            p.incluirDespesa(TipoDespesa.FIXA, "Transporte", 9000, Arrays.asList(1, 2, 3), true, 0);
            p.incluirDespesa(TipoDespesa.POR_PESSOA, "Almoço", 2000, Arrays.asList(1, 2, 3), true, 0);
            p.incluirDespesa(TipoDespesa.FIXA, "Atividade recreativa", 3000, Arrays.asList(1, 3), false, 3);
            p.incluirDespesa(TipoDespesa.POR_PESSOA, "Sobremesa", 1000, Arrays.asList(1, 2, 3), false, 1);
            return p;
        } catch (ValidacaoException e) {
            throw new IllegalStateException("Caso de referência inválido: " + e.getMessage(), e);
        }
    }

    /** Cenário próprio: dia na Praia do Futuro (dados inventados). */
    public static Planejamento diaDePraia() {
        try {
            Planejamento p = new Planejamento("Dia de praia (cenário próprio)");
            p.cadastrarParticipante(1, "Davi", 19000);
            p.cadastrarParticipante(2, "Elisa", 18000);
            p.cadastrarParticipante(3, "Felipe", 20000);
            p.cadastrarParticipante(4, "Gabi", 12000);
            p.incluirDespesa(TipoDespesa.FIXA, "Van", 18000, Arrays.asList(1, 2, 3, 4), true, 0);
            p.incluirDespesa(TipoDespesa.POR_PESSOA, "Almoço", 4500, Arrays.asList(1, 2, 3, 4), true, 0);
            p.incluirDespesa(TipoDespesa.FIXA, "Aluguel de barraca", 10001, Arrays.asList(1, 2, 3, 4), true, 0);
            p.incluirDespesa(TipoDespesa.POR_PESSOA, "Passeio de buggy", 6000, Arrays.asList(1, 2, 3), false, 4);
            p.incluirDespesa(TipoDespesa.FIXA, "Quadra de vôlei", 5000, Arrays.asList(1, 2, 3, 4), false, 2);
            return p;
        } catch (ValidacaoException e) {
            throw new IllegalStateException("Cenário próprio inválido: " + e.getMessage(), e);
        }
    }
}
