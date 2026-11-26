package biblioteca.modelo;

/**
 * Tipos de leitor. Cada tipo define o prazo do empréstimo e quantos
 * livros o leitor pode ter emprestados ao mesmo tempo.
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public enum TipoLeitor {

    ALUNO("Aluno", 7, 3),
    PROFESSOR("Professor", 14, 5);

    private final String descricao;
    private final int prazoDias;
    private final int limiteEmprestimos;

    TipoLeitor(String descricao, int prazoDias, int limiteEmprestimos) {
        this.descricao = descricao;
        this.prazoDias = prazoDias;
        this.limiteEmprestimos = limiteEmprestimos;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getPrazoDias() {
        return prazoDias;
    }

    public int getLimiteEmprestimos() {
        return limiteEmprestimos;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
