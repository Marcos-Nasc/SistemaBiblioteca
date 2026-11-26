package biblioteca.modelo;

/**
 * Superclasse abstrata de todas as classes de domínio do sistema.
 *
 * Reúne o que é comum a qualquer registro guardado no "banco de dados"
 * simulado: um código (chave primária). Cada subclasse é obrigada a
 * implementar sua própria validação e a forma como é exibida em uma
 * linha de tabela (polimorfismo).
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public abstract class Entidade {

    private int codigo;

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    /**
     * Verifica se os dados do objeto são válidos.
     *
     * @throws IllegalArgumentException com a mensagem do primeiro erro encontrado
     */
    public abstract void validar();

    /**
     * Devolve os valores do objeto na ordem das colunas da JTable.
     */
    public abstract Object[] toLinhaTabela();

    /**
     * Texto curto que identifica o registro (usado em combos e mensagens).
     */
    public abstract String getDescricao();

    /** Método auxiliar para as subclasses: verifica campo de texto obrigatório. */
    protected static void exigirTexto(String valor, String nomeCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" é obrigatório.");
        }
    }

    @Override
    public String toString() {
        return codigo + " - " + getDescricao();
    }
}
