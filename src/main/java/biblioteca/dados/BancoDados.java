package biblioteca.dados;

import biblioteca.modelo.Emprestimo;
import biblioteca.modelo.Leitor;
import biblioteca.modelo.Livro;

/**
 * "Banco de dados" simulado da aplicação.
 *
 * Usa o padrão Singleton: existe uma única instância compartilhada por
 * todas as telas, de modo que um livro cadastrado em uma janela aparece
 * imediatamente nas outras. Os dados ficam em memória enquanto o
 * programa estiver aberto.
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public final class BancoDados {

    private static BancoDados instancia;

    private final Tabela<Livro> livros = new Tabela<>("Livros");
    private final Tabela<Leitor> leitores = new Tabela<>("Leitores");
    private final Tabela<Emprestimo> emprestimos = new Tabela<>("Empréstimos");

    private BancoDados() {
    }

    public static synchronized BancoDados getInstancia() {
        if (instancia == null) {
            instancia = new BancoDados();
        }
        return instancia;
    }

    public Tabela<Livro> getLivros() {
        return livros;
    }

    public Tabela<Leitor> getLeitores() {
        return leitores;
    }

    public Tabela<Emprestimo> getEmprestimos() {
        return emprestimos;
    }
}
