package cabenobolso.model;

import java.io.Serializable;

/**
 * Pessoa que participa do passeio. O código é imutável e identifica o
 * participante; nome e orçamento podem ser alterados com validação.
 */
public class Participante implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int codigo;
    private String nome;
    private long orcamento; // em centavos

    public Participante(int codigo, String nome, long orcamento) throws ValidacaoException {
        if (codigo <= 0) {
            throw new ValidacaoException("O código do participante deve ser um número inteiro maior que zero.");
        }
        validarNome(nome);
        validarOrcamento(orcamento);
        this.codigo = codigo;
        this.nome = nome.trim();
        this.orcamento = orcamento;
    }

    public static void validarNome(String nome) throws ValidacaoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidacaoException("O nome do participante não pode ficar vazio.");
        }
    }

    public static void validarOrcamento(long orcamento) throws ValidacaoException {
        if (orcamento < 0) {
            throw new ValidacaoException("O orçamento não pode ser negativo.");
        }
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

    public void setNome(String nome) throws ValidacaoException {
        validarNome(nome);
        this.nome = nome.trim();
    }

    public void setOrcamento(long orcamento) throws ValidacaoException {
        validarOrcamento(orcamento);
        this.orcamento = orcamento;
    }

    @Override
    public String toString() {
        return codigo + " - " + nome;
    }
}
