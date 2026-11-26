package biblioteca.negocio;

/**
 * Exceção lançada quando uma operação viola uma regra de negócio
 * (ex.: emprestar um livro sem exemplares disponíveis).
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
