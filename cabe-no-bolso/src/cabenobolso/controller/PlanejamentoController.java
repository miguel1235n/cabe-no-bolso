package cabenobolso.controller;

import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;
import cabenobolso.model.ResultadoSimulacao;
import cabenobolso.model.Resumo;
import cabenobolso.model.SimuladorAlternativas;
import cabenobolso.model.TipoDespesa;
import cabenobolso.model.ValidacaoException;
import cabenobolso.persistence.PersistenciaException;
import cabenobolso.persistence.RepositorioPlanejamento;
import java.io.File;
import java.util.Collection;
import java.util.List;

/**
 * Controlador: recebe os textos digitados na visão, converte, encaminha ao
 * modelo e devolve o resultado. Não calcula nada e não conhece Swing.
 * Erros de validação voltam como ValidacaoException para a visão exibir.
 */
public class PlanejamentoController {

    private Planejamento planejamento = new Planejamento();
    private final RepositorioPlanejamento repositorio;

    public PlanejamentoController(RepositorioPlanejamento repositorio) {
        this.repositorio = repositorio;
    }

    // ------------------------------------------------------------ participantes

    public void cadastrarParticipante(String codigo, String nome, String orcamento)
            throws ValidacaoException {
        planejamento.cadastrarParticipante(lerCodigo(codigo), nome, Dinheiro.parse(orcamento, "Orçamento"));
    }

    public void alterarParticipante(String codigo, String nome, String orcamento)
            throws ValidacaoException {
        planejamento.alterarParticipante(lerCodigo(codigo), nome, Dinheiro.parse(orcamento, "Orçamento"));
    }

    public void excluirParticipante(int codigo) throws ValidacaoException {
        planejamento.removerParticipante(codigo);
    }

    public List<Participante> participantes() {
        return planejamento.getParticipantes();
    }

    // ----------------------------------------------------------------- despesas

    public void incluirDespesa(String descricao, String valor, TipoDespesa tipo,
                               Collection<Integer> codigos, boolean essencial, int prioridade)
            throws ValidacaoException {
        planejamento.incluirDespesa(tipo, descricao, Dinheiro.parse(valor, "Valor"), codigos, essencial, prioridade);
    }

    public void editarDespesa(int id, String descricao, String valor, TipoDespesa tipo,
                              Collection<Integer> codigos, boolean essencial, int prioridade)
            throws ValidacaoException {
        planejamento.editarDespesa(id, tipo, descricao, Dinheiro.parse(valor, "Valor"), codigos, essencial, prioridade);
    }

    public void excluirDespesa(int id) throws ValidacaoException {
        planejamento.excluirDespesa(id);
    }

    public List<Despesa> despesas() {
        return planejamento.getDespesas();
    }

    // ------------------------------------------------------- resumo e simulador

    public Resumo resumo() {
        return planejamento.gerarResumo();
    }

    public ResultadoSimulacao simular() throws ValidacaoException {
        return SimuladorAlternativas.simular(planejamento);
    }

    // -------------------------------------------------------------- persistência

    public void novoPlanejamento() {
        planejamento = new Planejamento();
    }

    public void usarPlanejamento(Planejamento outro) {
        planejamento = outro;
    }

    public void salvar(File arquivo) throws PersistenciaException {
        repositorio.salvar(planejamento, arquivo);
    }

    /** Se o carregamento falhar, o planejamento em uso continua exatamente como estava. */
    public void carregar(File arquivo) throws PersistenciaException {
        Planejamento lido = repositorio.carregar(arquivo);
        planejamento = lido;
    }

    private int lerCodigo(String texto) throws ValidacaoException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacaoException("O campo \"Código\" não pode ficar vazio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O código deve ser um número inteiro (recebido: " + texto.trim() + ").");
        }
    }
}
