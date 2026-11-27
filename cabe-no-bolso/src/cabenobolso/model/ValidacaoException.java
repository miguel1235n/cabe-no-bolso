package cabenobolso.model;

/**
 * Lançada quando uma entrada ou uma regra de negócio é violada.
 * A mensagem é pensada para ser mostrada diretamente ao usuário.
 */
public class ValidacaoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
