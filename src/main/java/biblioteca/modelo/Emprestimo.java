package biblioteca.modelo;

import biblioteca.util.Formato;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Classe de domínio Empréstimo: liga um Leitor a um Livro por um período.
 * Sabe calcular a própria situação (Ativo, Atrasado, Devolvido) e a multa.
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public class Emprestimo extends Entidade {

    /** Valor da multa por dia de atraso, em reais. */
    public static final double MULTA_POR_DIA = 2.00;
    /** Quantas vezes um empréstimo pode ser renovado. */
    public static final int MAX_RENOVACOES = 2;

    private Leitor leitor;
    private Livro livro;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao;
    private double multa;
    private int renovacoes;

    public Emprestimo() {
    }

    public Emprestimo(Leitor leitor, Livro livro, LocalDate dataEmprestimo) {
        this.leitor = leitor;
        this.livro = livro;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = dataEmprestimo.plusDays(leitor.getTipo().getPrazoDias());
    }

    public boolean isAtivo() {
        return dataDevolucao == null;
    }

    public boolean isAtrasado(LocalDate referencia) {
        return isAtivo() && referencia.isAfter(dataPrevista);
    }

    /** Dias de atraso em relação à data informada (0 se estiver no prazo). */
    public long diasAtraso(LocalDate referencia) {
        long dias = ChronoUnit.DAYS.between(dataPrevista, referencia);
        return Math.max(0, dias);
    }

    public double calcularMulta(LocalDate referencia) {
        return diasAtraso(referencia) * MULTA_POR_DIA;
    }

    /** Registra a devolução na data informada e calcula a multa. */
    public void registrarDevolucao(LocalDate data) {
        this.multa = calcularMulta(data);
        this.dataDevolucao = data;
    }

    /** Estende o prazo a partir da data informada. */
    public void renovar(LocalDate data) {
        this.dataPrevista = data.plusDays(leitor.getTipo().getPrazoDias());
        this.renovacoes++;
    }

    public String getSituacao(LocalDate referencia) {
        if (!isAtivo()) {
            return "Devolvido";
        }
        return isAtrasado(referencia) ? "Atrasado" : "Ativo";
    }

    @Override
    public void validar() {
        if (leitor == null) {
            throw new IllegalArgumentException("Selecione o leitor.");
        }
        if (livro == null) {
            throw new IllegalArgumentException("Selecione o livro.");
        }
        if (dataEmprestimo == null) {
            throw new IllegalArgumentException("Informe a data do empréstimo.");
        }
        if (dataDevolucao != null && dataDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A devolução não pode ser antes do empréstimo.");
        }
    }

    @Override
    public Object[] toLinhaTabela() {
        LocalDate hoje = LocalDate.now();
        return new Object[]{
            getCodigo(),
            leitor.getNome(),
            livro.getTitulo(),
            Formato.data(dataEmprestimo),
            Formato.data(dataPrevista),
            Formato.data(dataDevolucao),
            getSituacao(hoje),
            isAtivo() ? Formato.moeda(calcularMulta(hoje)) : Formato.moeda(multa)
        };
    }

    @Override
    public String getDescricao() {
        return livro.getTitulo() + " -> " + leitor.getNome();
    }

    // ----- getters -----
    public Leitor getLeitor() {
        return leitor;
    }

    public Livro getLivro() {
        return livro;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public double getMulta() {
        return multa;
    }

    public int getRenovacoes() {
        return renovacoes;
    }
}
