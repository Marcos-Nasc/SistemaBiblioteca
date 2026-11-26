package biblioteca.modelo;

import java.time.Year;

/**
 * Classe de domínio Livro: um título do acervo, com a quantidade de
 * exemplares que a biblioteca possui e quantos estão disponíveis.
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public class Livro extends Entidade {

    private String titulo;
    private String autor;
    private String editora;
    private int anoPublicacao;
    private int quantidadeTotal;
    private int quantidadeDisponivel;

    public Livro() {
    }

    public Livro(String titulo, String autor, String editora, int anoPublicacao, int quantidadeTotal) {
        this.titulo = titulo;
        this.autor = autor;
        this.editora = editora;
        this.anoPublicacao = anoPublicacao;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeDisponivel = quantidadeTotal;
    }

    /** Retira um exemplar do estoque (usado pelo empréstimo). */
    public void retirarExemplar() {
        if (quantidadeDisponivel <= 0) {
            throw new IllegalStateException("Não há exemplares disponíveis de \"" + titulo + "\".");
        }
        quantidadeDisponivel--;
    }

    /** Devolve um exemplar ao estoque (usado pela devolução). */
    public void devolverExemplar() {
        if (quantidadeDisponivel < quantidadeTotal) {
            quantidadeDisponivel++;
        }
    }

    public int getQuantidadeEmprestada() {
        return quantidadeTotal - quantidadeDisponivel;
    }

    /**
     * Altera o total de exemplares mantendo a quantidade emprestada.
     * Não permite um total menor do que o número de exemplares emprestados.
     */
    public void alterarQuantidadeTotal(int novoTotal) {
        int emprestados = getQuantidadeEmprestada();
        if (novoTotal < emprestados) {
            throw new IllegalArgumentException("Existem " + emprestados
                    + " exemplar(es) emprestado(s). O total não pode ser menor que isso.");
        }
        this.quantidadeTotal = novoTotal;
        this.quantidadeDisponivel = novoTotal - emprestados;
    }

    @Override
    public void validar() {
        exigirTexto(titulo, "Título");
        exigirTexto(autor, "Autor");
        int anoAtual = Year.now().getValue();
        if (anoPublicacao < 1450 || anoPublicacao > anoAtual) {
            throw new IllegalArgumentException("O ano de publicação deve estar entre 1450 e " + anoAtual + ".");
        }
        if (quantidadeTotal < 1) {
            throw new IllegalArgumentException("O livro deve ter pelo menos 1 exemplar.");
        }
    }

    @Override
    public Object[] toLinhaTabela() {
        return new Object[]{getCodigo(), titulo, autor, editora, anoPublicacao, quantidadeTotal, quantidadeDisponivel};
    }

    @Override
    public String getDescricao() {
        return titulo;
    }

    // ----- getters e setters -----
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEditora() {
        return editora;
    }

    public void setEditora(String editora) {
        this.editora = editora;
    }

    public int getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setAnoPublicacao(int anoPublicacao) {
        this.anoPublicacao = anoPublicacao;
    }

    public int getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }
}
