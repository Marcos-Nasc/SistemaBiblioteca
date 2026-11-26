package biblioteca.negocio;

import biblioteca.dados.BancoDados;
import biblioteca.dados.Tabela;
import biblioteca.modelo.Emprestimo;
import biblioteca.modelo.Leitor;
import biblioteca.modelo.Livro;
import biblioteca.modelo.TipoLeitor;
import java.time.LocalDate;
import java.util.List;

/**
 * Camada de negócio. Concentra as regras do sistema, de modo que as telas
 * só cuidam da interface e o "banco de dados" só cuida de guardar dados.
 *
 * Regras implementadas:
 * <ul>
 * <li>Não é permitido cadastrar duas vezes a mesma matrícula;</li>
 * <li>Um livro só pode ser emprestado se houver exemplar disponível;</li>
 * <li>O leitor respeita o limite do seu tipo (Aluno 3, Professor 5);</li>
 * <li>Leitor com empréstimo em atraso não pode pegar outro livro;</li>
 * <li>O mesmo leitor não pode ter dois exemplares do mesmo título;</li>
 * <li>Na devolução em atraso é cobrada multa de R$ 2,00 por dia;</li>
 * <li>Renovação só no prazo e no máximo 2 vezes;</li>
 * <li>Livros e leitores com histórico de empréstimos não podem ser excluídos.</li>
 * </ul>
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public class ServicoBiblioteca {

    private final Tabela<Livro> livros;
    private final Tabela<Leitor> leitores;
    private final Tabela<Emprestimo> emprestimos;

    public ServicoBiblioteca() {
        this(BancoDados.getInstancia());
    }

    public ServicoBiblioteca(BancoDados banco) {
        this.livros = banco.getLivros();
        this.leitores = banco.getLeitores();
        this.emprestimos = banco.getEmprestimos();
    }

    // =====================================================================
    // LIVROS
    // =====================================================================
    public Livro incluirLivro(Livro livro) {
        return livros.inserir(livro);
    }

    public void alterarLivro(int codigo, String titulo, String autor, String editora, int ano, int quantidade) {
        Livro livro = livros.buscarPorCodigo(codigo);
        if (livro == null) {
            throw new RegraNegocioException("Livro não encontrado.");
        }
        // valida em uma cópia para não deixar o objeto pela metade em caso de erro
        Livro teste = new Livro(titulo, autor, editora, ano, quantidade);
        teste.validar();
        livro.alterarQuantidadeTotal(quantidade);
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setEditora(editora);
        livro.setAnoPublicacao(ano);
        livros.alterar(livro);
    }

    public void excluirLivro(int codigo) {
        if (!emprestimos.consultar(e -> e.getLivro().getCodigo() == codigo).isEmpty()) {
            throw new RegraNegocioException("Este livro possui empréstimos registrados e não pode ser excluído.");
        }
        livros.excluir(codigo);
    }

    public List<Livro> listarLivros() {
        return livros.listarTodos();
    }

    public List<Livro> pesquisarLivros(String texto) {
        String t = normalizar(texto);
        return livros.consultar(l -> normalizar(l.getTitulo()).contains(t) || normalizar(l.getAutor()).contains(t));
    }

    public Livro buscarLivro(int codigo) {
        return livros.buscarPorCodigo(codigo);
    }

    // =====================================================================
    // LEITORES
    // =====================================================================
    public Leitor incluirLeitor(Leitor leitor) {
        verificarMatriculaUnica(leitor.getMatricula(), 0);
        return leitores.inserir(leitor);
    }

    public void alterarLeitor(int codigo, String matricula, String nome, String email, String telefone, TipoLeitor tipo) {
        Leitor leitor = leitores.buscarPorCodigo(codigo);
        if (leitor == null) {
            throw new RegraNegocioException("Leitor não encontrado.");
        }
        Leitor teste = new Leitor(matricula, nome, email, telefone, tipo);
        teste.validar();
        verificarMatriculaUnica(matricula, codigo);
        if (tipo != leitor.getTipo() && emprestimosAtivos(leitor) > tipo.getLimiteEmprestimos()) {
            throw new RegraNegocioException("O leitor tem mais empréstimos ativos do que o limite do tipo " + tipo + ".");
        }
        leitor.setMatricula(matricula);
        leitor.setNome(nome);
        leitor.setEmail(email);
        leitor.setTelefone(telefone);
        leitor.setTipo(tipo);
        leitores.alterar(leitor);
    }

    public void excluirLeitor(int codigo) {
        if (!emprestimos.consultar(e -> e.getLeitor().getCodigo() == codigo).isEmpty()) {
            throw new RegraNegocioException("Este leitor possui empréstimos registrados e não pode ser excluído.");
        }
        leitores.excluir(codigo);
    }

    public List<Leitor> listarLeitores() {
        return leitores.listarTodos();
    }

    public List<Leitor> pesquisarLeitores(String texto) {
        String t = normalizar(texto);
        return leitores.consultar(l -> normalizar(l.getNome()).contains(t) || l.getMatricula().contains(t));
    }

    public Leitor buscarLeitor(int codigo) {
        return leitores.buscarPorCodigo(codigo);
    }

    private void verificarMatriculaUnica(String matricula, int codigoIgnorado) {
        if (matricula == null) {
            return;
        }
        String m = matricula.trim();
        if (!leitores.consultar(l -> l.getMatricula().equals(m) && l.getCodigo() != codigoIgnorado).isEmpty()) {
            throw new RegraNegocioException("Já existe um leitor com a matrícula " + m + ".");
        }
    }

    // =====================================================================
    // EMPRÉSTIMOS (regras da tela de negócio)
    // =====================================================================
    public int emprestimosAtivos(Leitor leitor) {
        return emprestimos.consultar(e -> e.isAtivo() && e.getLeitor().getCodigo() == leitor.getCodigo()).size();
    }

    public int emprestimosAtrasados(Leitor leitor, LocalDate data) {
        return emprestimos.consultar(e -> e.isAtrasado(data) && e.getLeitor().getCodigo() == leitor.getCodigo()).size();
    }

    public Emprestimo registrarEmprestimo(Leitor leitor, Livro livro, LocalDate data) {
        if (leitor == null) {
            throw new RegraNegocioException("Selecione o leitor.");
        }
        if (livro == null) {
            throw new RegraNegocioException("Selecione o livro.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data do empréstimo não pode ser futura.");
        }
        if (emprestimosAtrasados(leitor, data) > 0) {
            throw new RegraNegocioException(leitor.getNome()
                    + " possui empréstimo em atraso. Regularize a devolução antes de um novo empréstimo.");
        }
        int limite = leitor.getTipo().getLimiteEmprestimos();
        if (emprestimosAtivos(leitor) >= limite) {
            throw new RegraNegocioException(leitor.getNome() + " já atingiu o limite de "
                    + limite + " empréstimos para o tipo " + leitor.getTipo() + ".");
        }
        boolean jaTemTitulo = !emprestimos.consultar(e -> e.isAtivo()
                && e.getLeitor().getCodigo() == leitor.getCodigo()
                && e.getLivro().getCodigo() == livro.getCodigo()).isEmpty();
        if (jaTemTitulo) {
            throw new RegraNegocioException(leitor.getNome() + " já está com um exemplar de \"" + livro.getTitulo() + "\".");
        }
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraNegocioException("Não há exemplares disponíveis de \"" + livro.getTitulo() + "\".");
        }
        Emprestimo emp = new Emprestimo(leitor, livro, data);
        emprestimos.inserir(emp);
        livro.retirarExemplar();
        return emp;
    }

    /** Registra a devolução e devolve o valor da multa cobrada. */
    public double registrarDevolucao(int codigoEmprestimo, LocalDate data) {
        Emprestimo emp = buscarEmprestimoObrigatorio(codigoEmprestimo);
        if (!emp.isAtivo()) {
            throw new RegraNegocioException("Este empréstimo já foi devolvido em "
                    + biblioteca.util.Formato.data(emp.getDataDevolucao()) + ".");
        }
        if (data.isBefore(emp.getDataEmprestimo())) {
            throw new RegraNegocioException("A data de devolução não pode ser anterior à data do empréstimo.");
        }
        emp.registrarDevolucao(data);
        emp.getLivro().devolverExemplar();
        emprestimos.alterar(emp);
        return emp.getMulta();
    }

    public void renovarEmprestimo(int codigoEmprestimo, LocalDate data) {
        Emprestimo emp = buscarEmprestimoObrigatorio(codigoEmprestimo);
        if (!emp.isAtivo()) {
            throw new RegraNegocioException("Não é possível renovar um empréstimo já devolvido.");
        }
        if (emp.isAtrasado(data)) {
            throw new RegraNegocioException("Empréstimo em atraso não pode ser renovado. Faça a devolução.");
        }
        if (emp.getRenovacoes() >= Emprestimo.MAX_RENOVACOES) {
            throw new RegraNegocioException("Limite de " + Emprestimo.MAX_RENOVACOES + " renovações atingido.");
        }
        emp.renovar(data);
        emprestimos.alterar(emp);
    }

    /** Exclui (cancela) um empréstimo. Se estiver ativo, o exemplar volta ao acervo. */
    public void excluirEmprestimo(int codigoEmprestimo) {
        Emprestimo emp = buscarEmprestimoObrigatorio(codigoEmprestimo);
        if (emp.isAtivo()) {
            emp.getLivro().devolverExemplar();
        }
        emprestimos.excluir(codigoEmprestimo);
    }

    public Emprestimo buscarEmprestimo(int codigo) {
        return emprestimos.buscarPorCodigo(codigo);
    }

    /**
     * Consulta de empréstimos.
     *
     * @param situacao "Todos", "Ativos", "Atrasados" ou "Devolvidos"
     * @param texto parte do nome do leitor ou do título do livro
     */
    public List<Emprestimo> consultarEmprestimos(String situacao, String texto, LocalDate hoje) {
        String t = normalizar(texto);
        return emprestimos.consultar(e -> {
            boolean filtroSituacao;
            switch (situacao == null ? "Todos" : situacao) {
                case "Ativos":
                    filtroSituacao = e.isAtivo();
                    break;
                case "Atrasados":
                    filtroSituacao = e.isAtrasado(hoje);
                    break;
                case "Devolvidos":
                    filtroSituacao = !e.isAtivo();
                    break;
                default:
                    filtroSituacao = true;
            }
            boolean filtroTexto = t.isEmpty()
                    || normalizar(e.getLeitor().getNome()).contains(t)
                    || normalizar(e.getLivro().getTitulo()).contains(t);
            return filtroSituacao && filtroTexto;
        });
    }

    public int totalAtivos() {
        return emprestimos.consultar(Emprestimo::isAtivo).size();
    }

    public int totalAtrasados(LocalDate hoje) {
        return emprestimos.consultar(e -> e.isAtrasado(hoje)).size();
    }

    public int totalDevolvidos() {
        return emprestimos.consultar(e -> !e.isAtivo()).size();
    }

    public double totalMultasRecebidas() {
        double soma = 0;
        for (Emprestimo e : emprestimos.consultar(e -> !e.isAtivo())) {
            soma += e.getMulta();
        }
        return soma;
    }

    public int totalExemplaresDisponiveis() {
        int soma = 0;
        for (Livro l : livros.listarTodos()) {
            soma += l.getQuantidadeDisponivel();
        }
        return soma;
    }

    private Emprestimo buscarEmprestimoObrigatorio(int codigo) {
        Emprestimo emp = emprestimos.buscarPorCodigo(codigo);
        if (emp == null) {
            throw new RegraNegocioException("Empréstimo não encontrado.");
        }
        return emp;
    }

    private static String normalizar(String s) {
        if (s == null) {
            return "";
        }
        return java.text.Normalizer.normalize(s.trim().toLowerCase(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    // =====================================================================
    // DADOS INICIAIS (para o sistema já abrir com exemplos)
    // =====================================================================
    public void carregarDadosIniciais() {
        if (livros.quantidade() > 0) {
            return;
        }
        Livro l1 = incluirLivro(new Livro("Dom Casmurro", "Machado de Assis", "Garnier", 1899, 3));
        Livro l2 = incluirLivro(new Livro("Código Limpo", "Robert C. Martin", "Alta Books", 2009, 2));
        Livro l3 = incluirLivro(new Livro("Java: Como Programar", "Paul Deitel; Harvey Deitel", "Pearson", 2016, 4));
        incluirLivro(new Livro("Estruturas de Dados e Algoritmos em Java", "Michael T. Goodrich", "Bookman", 2013, 2));
        Livro l5 = incluirLivro(new Livro("O Programador Pragmático", "Andrew Hunt; David Thomas", "Bookman", 2010, 1));

        Leitor a1 = incluirLeitor(new Leitor("1250101111", "Ana Beatriz Souza", "ana.souza@email.com", "(21) 98888-1111", TipoLeitor.ALUNO));
        Leitor p1 = incluirLeitor(new Leitor("9000123", "Carlos Eduardo Lima", "carlos.lima@email.com", "(21) 97777-2222", TipoLeitor.PROFESSOR));
        Leitor a2 = incluirLeitor(new Leitor("1250102222", "Juliana Ferreira", "juliana.f@email.com", "(21) 96666-3333", TipoLeitor.ALUNO));
        incluirLeitor(new Leitor("1250103333", "Rafael Monteiro", "rafael.m@email.com", "(21) 95555-4444", TipoLeitor.ALUNO));

        LocalDate hoje = LocalDate.now();
        registrarEmprestimo(a1, l2, hoje.minusDays(3));                 // ativo, no prazo
        registrarEmprestimo(a2, l1, hoje.minusDays(12));                // atrasado (prazo de 7 dias)
        Emprestimo antigo = registrarEmprestimo(p1, l3, hoje.minusDays(40));
        registrarDevolucao(antigo.getCodigo(), hoje.minusDays(30));     // devolvido no prazo
        registrarEmprestimo(p1, l5, hoje.minusDays(5));                 // ativo; último exemplar
    }
}
