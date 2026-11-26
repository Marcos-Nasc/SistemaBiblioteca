package biblioteca.modelo;

/**
 * Classe de domínio Leitor: pessoa cadastrada que pode pegar livros
 * emprestados. O tipo (Aluno ou Professor) define prazo e limite.
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public class Leitor extends Entidade {

    private String matricula;
    private String nome;
    private String email;
    private String telefone;
    private TipoLeitor tipo;

    public Leitor() {
    }

    public Leitor(String matricula, String nome, String email, String telefone, TipoLeitor tipo) {
        this.matricula = matricula;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.tipo = tipo;
    }

    @Override
    public void validar() {
        exigirTexto(matricula, "Matrícula");
        if (!matricula.trim().matches("\\d{4,12}")) {
            throw new IllegalArgumentException("A matrícula deve conter apenas números (4 a 12 dígitos).");
        }
        exigirTexto(nome, "Nome");
        if (nome.trim().length() < 3) {
            throw new IllegalArgumentException("O nome deve ter pelo menos 3 letras.");
        }
        exigirTexto(email, "E-mail");
        if (!email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Informe um e-mail válido (ex.: nome@dominio.com).");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Selecione o tipo do leitor.");
        }
    }

    @Override
    public Object[] toLinhaTabela() {
        return new Object[]{getCodigo(), matricula, nome, tipo, email, telefone};
    }

    @Override
    public String getDescricao() {
        return nome + " (" + tipo + ")";
    }

    // ----- getters e setters -----
    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public TipoLeitor getTipo() {
        return tipo;
    }

    public void setTipo(TipoLeitor tipo) {
        this.tipo = tipo;
    }
}
