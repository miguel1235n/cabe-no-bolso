package cabenobolso.test;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.CasoReferencia;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Planejamento;
import cabenobolso.model.ResultadoSimulacao;
import cabenobolso.model.Resumo;
import cabenobolso.model.SimuladorAlternativas;
import cabenobolso.model.TipoDespesa;
import cabenobolso.model.ValidacaoException;
import cabenobolso.persistence.PersistenciaArquivo;
import cabenobolso.persistence.PersistenciaException;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Testes manuais automatizados da seção 4 da proposta, sem biblioteca externa.
 * Cada caso registra entrada, resultado esperado, resultado obtido e status.
 * A saída vai para o console e para docs/evidencias/testes.tsv.
 *
 * Execução: java -cp out cabenobolso.test.TestesCabeNoBolso
 */
public class TestesCabeNoBolso {

    /** Resultado de uma verificação. */
    private static class Resultado {
        final String obtido;
        final boolean ok;

        Resultado(String obtido, boolean ok) {
            this.obtido = obtido;
            this.ok = ok;
        }
    }

    private interface Verificacao {
        Resultado executar() throws Exception;
    }

    private static final List<String[]> LINHAS = new ArrayList<>();
    private static int falhas = 0;

    private static void caso(String id, String cenario, String entrada, String esperado, Verificacao v) {
        String obtido;
        boolean ok;
        try {
            Resultado r = v.executar();
            obtido = r.obtido;
            ok = r.ok;
        } catch (Exception e) {
            obtido = "Exceção inesperada: " + e;
            ok = false;
        }
        if (!ok) {
            falhas++;
        }
        LINHAS.add(new String[]{id, cenario, entrada, esperado, obtido, ok ? "PASSOU" : "FALHOU"});
    }

    private static String reais(long centavos) {
        return Dinheiro.formatar(centavos).replace("R$ ", "");
    }

    /** Executa uma ação que deve ser recusada e confirma que o estado não mudou. */
    private static Resultado recusado(Planejamento p, Acao acao) {
        String antes = p.gerarResumo().toTexto();
        try {
            acao.executar();
            return new Resultado("Aceitou a operação (deveria recusar)", false);
        } catch (ValidacaoException e) {
            boolean intacto = antes.equals(p.gerarResumo().toTexto());
            return new Resultado("Recusado: \"" + e.getMessage() + "\"; estado " + (intacto ? "inalterado" : "ALTERADO"), intacto);
        }
    }

    private interface Acao {
        void executar() throws ValidacaoException;
    }

    public static void main(String[] args) throws Exception {
        File pasta = Files.createTempDirectory("cnb-testes").toFile();

        // T01 caso de referência
        caso("T01", "Caso de referência (seção 4)",
                "3 participantes, 4 despesas do passeio da turma",
                "Ana 75,00; Bruno 60,00; Carla 75,00; total 210,00; Ana e Carla excedem 5,00; Bruno dentro",
                () -> {
                    Resumo r = CasoReferencia.passeioDaTurma().gerarResumo();
                    String obtido = "Ana " + reais(r.doParticipante(1).getTotal())
                            + "; Bruno " + reais(r.doParticipante(2).getTotal())
                            + "; Carla " + reais(r.doParticipante(3).getTotal())
                            + "; total " + reais(r.getCustoTotal())
                            + "; Ana " + r.doParticipante(1).situacao()
                            + "; Bruno " + r.doParticipante(2).situacao()
                            + "; Carla " + r.doParticipante(3).situacao();
                    boolean ok = r.doParticipante(1).getTotal() == 7500 && r.doParticipante(2).getTotal() == 6000
                            && r.doParticipante(3).getTotal() == 7500 && r.getCustoTotal() == 21000
                            && r.doParticipante(1).excedente() == 500 && r.doParticipante(3).excedente() == 500
                            && r.doParticipante(2).dentroDoOrcamento();
                    return new Resultado(obtido, ok);
                });

        // T01b detalhamento por despesa
        caso("T01b", "Caso de referência: valores por despesa",
                "Transporte, Almoço, Atividade, Sobremesa por participante",
                "Ana 30,00/20,00/15,00/10,00; Bruno 30,00/20,00/0,00/10,00; Carla 30,00/20,00/15,00/10,00",
                () -> {
                    Resumo r = CasoReferencia.passeioDaTurma().gerarResumo();
                    StringBuilder sb = new StringBuilder();
                    long[][] esperado = {{3000, 2000, 1500, 1000}, {3000, 2000, 0, 1000}, {3000, 2000, 1500, 1000}};
                    boolean ok = true;
                    String[] nomes = {"Ana", "Bruno", "Carla"};
                    for (int i = 0; i < 3; i++) {
                        sb.append(i > 0 ? "; " : "").append(nomes[i]).append(' ');
                        for (int j = 0; j < 4; j++) {
                            long v = r.doParticipante(i + 1).valorNaDespesa(j + 1);
                            sb.append(j > 0 ? "/" : "").append(reais(v));
                            ok &= v == esperado[i][j];
                        }
                    }
                    return new Resultado(sb.toString(), ok);
                });

        // T02 centavos
        caso("T02", "Centavos no rateio",
                "Despesa fixa de R$ 100,00 para os códigos 1, 2 e 3",
                "33,34; 33,33; 33,33 (soma 100,00)",
                () -> {
                    Planejamento p = trio();
                    Despesa d = p.incluirDespesa(TipoDespesa.FIXA, "Aluguel", 10000, Arrays.asList(1, 2, 3), true, 0);
                    List<Long> v = new ArrayList<>(d.ratear().values());
                    long soma = v.get(0) + v.get(1) + v.get(2);
                    boolean ok = v.get(0) == 3334 && v.get(1) == 3333 && v.get(2) == 3333 && soma == 10000;
                    return new Resultado(reais(v.get(0)) + "; " + reais(v.get(1)) + "; " + reais(v.get(2))
                            + " (soma " + reais(soma) + ")", ok);
                });

        caso("T02b", "Centavos com seleção parcial",
                "Despesa fixa de R$ 100,01 para os códigos 3 e 1 (informados fora de ordem)",
                "Código 1 paga 50,01; código 3 paga 50,00",
                () -> {
                    Planejamento p = trio();
                    Despesa d = p.incluirDespesa(TipoDespesa.FIXA, "Kit", 10001, Arrays.asList(3, 1), true, 0);
                    long c1 = d.ratear().get(1);
                    long c3 = d.ratear().get(3);
                    return new Resultado("Código 1 paga " + reais(c1) + "; código 3 paga " + reais(c3),
                            c1 == 5001 && c3 == 5000);
                });

        // T03 entradas inválidas
        caso("T03a", "Despesa sem participantes", "Despesa fixa R$ 50,00 sem ninguém selecionado",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.incluirDespesa(TipoDespesa.FIXA, "Lancha", 5000,
                            Collections.<Integer>emptyList(), true, 0));
                });
        caso("T03b", "Valor negativo", "Despesa com valor -10,00",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.incluirDespesa(TipoDespesa.FIXA, "Lancha", -1000,
                            Arrays.asList(1), true, 0));
                });
        caso("T03c", "Valor zero", "Despesa com valor 0,00",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.incluirDespesa(TipoDespesa.FIXA, "Lancha", 0,
                            Arrays.asList(1), true, 0));
                });
        caso("T03d", "Descrição vazia", "Despesa com descrição em branco",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.incluirDespesa(TipoDespesa.FIXA, "   ", 5000,
                            Arrays.asList(1), true, 0));
                });
        caso("T03e", "Campo de valor vazio (tela)", "Controlador recebe valor \"\"",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    PlanejamentoController c = new PlanejamentoController(new PersistenciaArquivo());
                    c.usarPlanejamento(CasoReferencia.passeioDaTurma());
                    String antes = c.resumo().toTexto();
                    try {
                        c.incluirDespesa("Lancha", "", TipoDespesa.FIXA, Arrays.asList(1), true, 0);
                        return new Resultado("Aceitou", false);
                    } catch (ValidacaoException e) {
                        boolean intacto = antes.equals(c.resumo().toTexto());
                        return new Resultado("Recusado: \"" + e.getMessage() + "\"; estado "
                                + (intacto ? "inalterado" : "ALTERADO"), intacto);
                    }
                });
        caso("T03f", "Texto no lugar de número (tela)", "Controlador recebe valor \"abc\"",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    PlanejamentoController c = new PlanejamentoController(new PersistenciaArquivo());
                    c.usarPlanejamento(CasoReferencia.passeioDaTurma());
                    String antes = c.resumo().toTexto();
                    try {
                        c.incluirDespesa("Lancha", "abc", TipoDespesa.FIXA, Arrays.asList(1), true, 0);
                        return new Resultado("Aceitou", false);
                    } catch (ValidacaoException e) {
                        boolean intacto = antes.equals(c.resumo().toTexto());
                        return new Resultado("Recusado: \"" + e.getMessage() + "\"; estado "
                                + (intacto ? "inalterado" : "ALTERADO"), intacto);
                    }
                });
        caso("T03g", "Código de participante duplicado", "Cadastrar código 1 de novo",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.cadastrarParticipante(1, "Outro", 5000));
                });
        caso("T03h", "Orçamento negativo", "Cadastrar participante com orçamento -1,00",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.cadastrarParticipante(9, "Diego", -100));
                });
        caso("T03i", "Participante repetido na despesa", "Despesa com códigos 1, 1 e 2",
                "Recusar com mensagem e sem alterar os dados",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.incluirDespesa(TipoDespesa.FIXA, "Lancha", 5000,
                            Arrays.asList(1, 1, 2), true, 0));
                });
        caso("T03j", "Orçamento zero é aceito", "Cadastrar participante com orçamento 0,00",
                "Aceitar (orçamento maior ou igual a zero)",
                () -> {
                    Planejamento p = new Planejamento();
                    p.cadastrarParticipante(1, "Zeca", 0);
                    return new Resultado("Aceito, orçamento " + reais(p.getParticipantes().get(0).getOrcamento()),
                            p.getParticipantes().size() == 1);
                });

        // T04 alteração de orçamento
        caso("T04", "Alteração de orçamento", "Caso principal; orçamento da Ana passa de 70,00 para 80,00",
                "Custo da Ana continua 75,00 e passa a estar dentro do limite",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    p.alterarParticipante(1, "Ana", 8000);
                    Resumo.Linha ana = p.gerarResumo().doParticipante(1);
                    return new Resultado("Ana " + reais(ana.getTotal()) + "; " + ana.situacao(),
                            ana.getTotal() == 7500 && ana.dentroDoOrcamento());
                });

        // T05 exclusão de despesa
        caso("T05", "Exclusão de despesa", "Caso principal original; excluir a atividade recreativa",
                "R$ 60,00 por pessoa e R$ 180,00 no total",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    p.excluirDespesa(3);
                    Resumo r = p.gerarResumo();
                    boolean ok = r.getCustoTotal() == 18000;
                    StringBuilder sb = new StringBuilder();
                    for (Resumo.Linha l : r.getParticipantes()) {
                        ok &= l.getTotal() == 6000;
                        sb.append(l.getNome()).append(' ').append(reais(l.getTotal())).append("; ");
                    }
                    return new Resultado(sb + "total " + reais(r.getCustoTotal()), ok);
                });
        caso("T05b", "Exclusão de participante com despesa", "Excluir a Ana, que participa de despesas",
                "Recusar enquanto houver despesas vinculadas",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    return recusado(p, () -> p.removerParticipante(1));
                });
        caso("T05c", "Exclusão de participante sem vínculo", "Excluir participante recém-cadastrado, sem despesas",
                "Aceitar a exclusão",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    p.cadastrarParticipante(4, "Davi", 5000);
                    p.removerParticipante(4);
                    return new Resultado("Participantes restantes: " + p.getParticipantes().size(),
                            p.getParticipantes().size() == 3);
                });

        // T06 salvar e reiniciar
        caso("T06", "Salvar e reiniciar", "Salvar o caso principal, abrir de novo (duas vezes) em um controlador novo",
                "Mesmos dados, vínculos e resultados; 3 participantes e 4 despesas, sem duplicar",
                () -> {
                    File arq = new File(pasta, "caso.cnb");
                    PlanejamentoController a = new PlanejamentoController(new PersistenciaArquivo());
                    a.usarPlanejamento(CasoReferencia.passeioDaTurma());
                    String antes = a.resumo().toTexto();
                    a.salvar(arq);
                    PlanejamentoController b = new PlanejamentoController(new PersistenciaArquivo());
                    b.carregar(arq);
                    b.carregar(arq); // carregar de novo não pode duplicar registros
                    String depois = b.resumo().toTexto();
                    boolean ok = antes.equals(depois) && b.participantes().size() == 3 && b.despesas().size() == 4;
                    return new Resultado(b.participantes().size() + " participantes, " + b.despesas().size()
                            + " despesas, total " + reais(b.resumo().getCustoTotal())
                            + "; resumo " + (antes.equals(depois) ? "idêntico ao salvo" : "DIFERENTE do salvo"), ok);
                });

        // T07 problemas de arquivo
        caso("T07a", "Arquivo ausente", "Abrir arquivo que não existe, com planejamento em uso",
                "Mensagem de erro; planejamento em uso preservado",
                () -> {
                    PlanejamentoController c = new PlanejamentoController(new PersistenciaArquivo());
                    c.usarPlanejamento(CasoReferencia.passeioDaTurma());
                    String antes = c.resumo().toTexto();
                    try {
                        c.carregar(new File(pasta, "nao-existe.cnb"));
                        return new Resultado("Carregou (deveria falhar)", false);
                    } catch (PersistenciaException e) {
                        boolean ok = antes.equals(c.resumo().toTexto());
                        return new Resultado("Erro: \"" + e.getMessage() + "\"; em uso " + (ok ? "preservado" : "PERDIDO"), ok);
                    }
                });
        caso("T07b", "Arquivo inválido", "Abrir arquivo com texto qualquer, com planejamento em uso",
                "Mensagem de erro; planejamento em uso preservado",
                () -> {
                    File lixo = new File(pasta, "lixo.cnb");
                    Files.write(lixo.toPath(), "isto não é um planejamento".getBytes(StandardCharsets.UTF_8));
                    PlanejamentoController c = new PlanejamentoController(new PersistenciaArquivo());
                    c.usarPlanejamento(CasoReferencia.passeioDaTurma());
                    String antes = c.resumo().toTexto();
                    try {
                        c.carregar(lixo);
                        return new Resultado("Carregou (deveria falhar)", false);
                    } catch (PersistenciaException e) {
                        boolean ok = antes.equals(c.resumo().toTexto());
                        return new Resultado("Erro: \"" + e.getMessage() + "\"; em uso " + (ok ? "preservado" : "PERDIDO"), ok);
                    }
                });
        caso("T07c", "Arquivo vazio", "Abrir arquivo de 0 bytes",
                "Mensagem de erro; planejamento em uso preservado",
                () -> {
                    File vazio = new File(pasta, "vazio.cnb");
                    Files.write(vazio.toPath(), new byte[0]);
                    PlanejamentoController c = new PlanejamentoController(new PersistenciaArquivo());
                    c.usarPlanejamento(CasoReferencia.passeioDaTurma());
                    String antes = c.resumo().toTexto();
                    try {
                        c.carregar(vazio);
                        return new Resultado("Carregou (deveria falhar)", false);
                    } catch (PersistenciaException e) {
                        boolean ok = antes.equals(c.resumo().toTexto());
                        return new Resultado("Erro: \"" + e.getMessage() + "\"; em uso " + (ok ? "preservado" : "PERDIDO"), ok);
                    }
                });
        caso("T07d", "Iniciar planejamento vazio", "Escolher novo planejamento",
                "Planejamento sem participantes nem despesas, custo total 0,00",
                () -> {
                    PlanejamentoController c = new PlanejamentoController(new PersistenciaArquivo());
                    c.usarPlanejamento(CasoReferencia.passeioDaTurma());
                    c.novoPlanejamento();
                    boolean ok = c.participantes().isEmpty() && c.despesas().isEmpty()
                            && c.resumo().getCustoTotal() == 0;
                    return new Resultado(c.participantes().size() + " participantes, " + c.despesas().size()
                            + " despesas, total " + reais(c.resumo().getCustoTotal()), ok);
                });

        // T08 e T09 simulador (objetivo extra)
        caso("T08", "Simulador: caso de referência", "Transporte e almoço essenciais; atividade opcional prioridade 3; sobremesa opcional prioridade 1",
                "Retirar a sobremesa e manter a atividade: Ana 65,00; Bruno 50,00; Carla 65,00; total 180,00",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    String antes = p.gerarResumo().toTexto();
                    ResultadoSimulacao r = SimuladorAlternativas.simular(p);
                    boolean ok = r.isViavel() && r.getRetiradas().size() == 1
                            && r.getRetiradas().get(0).getDescricao().equals("Sobremesa")
                            && r.getTotaisNovos().get(1) == 6500 && r.getTotaisNovos().get(2) == 5000
                            && r.getTotaisNovos().get(3) == 6500 && r.getCustoTotal() == 18000
                            && r.getPrioridadeTotal() == 3
                            && antes.equals(p.gerarResumo().toTexto());
                    return new Resultado("Retirada: " + r.getRetiradas().get(0).getDescricao()
                            + "; Ana " + reais(r.getTotaisNovos().get(1)) + "; Bruno " + reais(r.getTotaisNovos().get(2))
                            + "; Carla " + reais(r.getTotaisNovos().get(3)) + "; total " + reais(r.getCustoTotal())
                            + "; original " + (antes.equals(p.gerarResumo().toTexto()) ? "preservado" : "ALTERADO"), ok);
                });
        caso("T09", "Simulador: caso sem solução", "Mesmo caso, com orçamento da Ana em R$ 40,00",
                "Sem solução: essenciais da Ana custam 50,00 (excesso de 10,00)",
                () -> {
                    Planejamento p = CasoReferencia.passeioDaTurma();
                    p.alterarParticipante(1, "Ana", 4000);
                    String antes = p.gerarResumo().toTexto();
                    ResultadoSimulacao r = SimuladorAlternativas.simular(p);
                    boolean ok = !r.isViavel() && r.getExcessosEssenciais().size() == 1
                            && r.getExcessosEssenciais().get(1) == 1000
                            && antes.equals(p.gerarResumo().toTexto());
                    return new Resultado((r.isViavel() ? "Com solução" : "Sem solução") + "; excesso da Ana "
                            + reais(r.getExcessosEssenciais().containsKey(1) ? r.getExcessosEssenciais().get(1) : 0)
                            + "; original " + (antes.equals(p.gerarResumo().toTexto()) ? "preservado" : "ALTERADO"), ok);
                });
        caso("T10", "Simulador: escolha ótima (não gulosa)",
                "Uma pessoa com orçamento 100,00; opcionais X 60,00 prioridade 5, Y 50,00 prioridade 3, Z 50,00 prioridade 3",
                "Manter Y e Z (prioridade 6) e retirar X; a escolha gulosa por prioridade daria apenas 5",
                () -> {
                    Planejamento p = new Planejamento();
                    p.cadastrarParticipante(1, "Solo", 10000);
                    p.incluirDespesa(TipoDespesa.FIXA, "X", 6000, Arrays.asList(1), false, 5);
                    p.incluirDespesa(TipoDespesa.FIXA, "Y", 5000, Arrays.asList(1), false, 3);
                    p.incluirDespesa(TipoDespesa.FIXA, "Z", 5000, Arrays.asList(1), false, 3);
                    ResultadoSimulacao r = SimuladorAlternativas.simular(p);
                    boolean ok = r.isViavel() && r.getPrioridadeTotal() == 6 && r.getRetiradas().size() == 1
                            && r.getRetiradas().get(0).getDescricao().equals("X");
                    return new Resultado("Prioridade total " + r.getPrioridadeTotal() + "; retirada: "
                            + (r.getRetiradas().isEmpty() ? "nenhuma" : r.getRetiradas().get(0).getDescricao()), ok);
                });
        caso("T11", "Simulador: mais de dez opcionais", "Planejamento com 11 despesas opcionais",
                "Recusar com mensagem (limite de 10 opcionais)",
                () -> {
                    Planejamento p = new Planejamento();
                    p.cadastrarParticipante(1, "Solo", 100000);
                    for (int i = 1; i <= 11; i++) {
                        p.incluirDespesa(TipoDespesa.FIXA, "Item " + i, 100, Arrays.asList(1), false, 1);
                    }
                    try {
                        SimuladorAlternativas.simular(p);
                        return new Resultado("Simulou (deveria recusar)", false);
                    } catch (ValidacaoException e) {
                        return new Resultado("Recusado: \"" + e.getMessage() + "\"", true);
                    }
                });
        caso("T12", "Cenário próprio (dia de praia)", "4 participantes, 5 despesas fictícias; simulador em seguida",
                "Davi 187,51; Elisa 187,50; Felipe 187,50; Gabi 127,50; simulador retira a quadra e mantém o buggy",
                () -> {
                    Planejamento p = CasoReferencia.diaDePraia();
                    Resumo r = p.gerarResumo();
                    ResultadoSimulacao s = SimuladorAlternativas.simular(p);
                    boolean ok = r.doParticipante(1).getTotal() == 18751 && r.doParticipante(2).getTotal() == 18750
                            && r.doParticipante(3).getTotal() == 18750 && r.doParticipante(4).getTotal() == 12750
                            && s.isViavel() && s.getRetiradas().size() == 1
                            && s.getRetiradas().get(0).getDescricao().equals("Quadra de vôlei");
                    return new Resultado("Davi " + reais(r.doParticipante(1).getTotal())
                            + "; Elisa " + reais(r.doParticipante(2).getTotal())
                            + "; Felipe " + reais(r.doParticipante(3).getTotal())
                            + "; Gabi " + reais(r.doParticipante(4).getTotal())
                            + "; simulador retira " + (s.getRetiradas().isEmpty() ? "nada" : s.getRetiradas().get(0).getDescricao()), ok);
                });

        imprimirEGravar();
        System.exit(falhas == 0 ? 0 : 1);
    }

    private static Planejamento trio() throws ValidacaoException {
        Planejamento p = new Planejamento();
        p.cadastrarParticipante(1, "Ana", 7000);
        p.cadastrarParticipante(2, "Bruno", 6000);
        p.cadastrarParticipante(3, "Carla", 7000);
        return p;
    }

    private static void imprimirEGravar() throws IOException {
        File destino = new File("docs/evidencias/testes.tsv");
        destino.getParentFile().mkdirs();
        try (PrintWriter out = new PrintWriter(destino, "UTF-8")) {
            out.println("id\tcenario\tentrada\tesperado\tobtido\tstatus");
            for (String[] l : LINHAS) {
                out.println(String.join("\t", l));
            }
        }
        for (String[] l : LINHAS) {
            System.out.println("[" + l[5] + "] " + l[0] + " " + l[1]);
            System.out.println("   entrada : " + l[2]);
            System.out.println("   esperado: " + l[3]);
            System.out.println("   obtido  : " + l[4]);
        }
        System.out.println();
        System.out.println((LINHAS.size() - falhas) + " de " + LINHAS.size() + " testes passaram.");
    }
}
