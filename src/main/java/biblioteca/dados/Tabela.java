package biblioteca.dados;

import biblioteca.modelo.Entidade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Simula uma tabela de banco de dados em memória.
 *
 * É uma classe genérica: a mesma implementação serve para Livro, Leitor
 * e Empréstimo, pois todos herdam de Entidade. A tabela gera o código
 * (chave primária) automaticamente, como um campo auto incremento.
 *
 * @param <T> tipo de registro guardado na tabela
 * @author Marcos Paulo do Nascimento Correia
 */
public class Tabela<T extends Entidade> {

    private final String nome;
    private final List<T> registros = new ArrayList<>();
    private int proximoCodigo = 1;

    public Tabela(String nome) {
        this.nome = nome;
    }

    /** INSERT: valida, gera o código e grava o registro. */
    public T inserir(T registro) {
        registro.validar();
        registro.setCodigo(proximoCodigo++);
        registros.add(registro);
        return registro;
    }

    /** UPDATE: substitui o registro que tem o mesmo código. */
    public void alterar(T registro) {
        registro.validar();
        int pos = posicao(registro.getCodigo());
        if (pos < 0) {
            throw new IllegalArgumentException(nome + ": registro " + registro.getCodigo() + " não encontrado.");
        }
        registros.set(pos, registro);
    }

    /** DELETE: remove o registro pelo código. */
    public void excluir(int codigo) {
        int pos = posicao(codigo);
        if (pos < 0) {
            throw new IllegalArgumentException(nome + ": registro " + codigo + " não encontrado.");
        }
        registros.remove(pos);
    }

    /** SELECT ... WHERE codigo = ? */
    public T buscarPorCodigo(int codigo) {
        int pos = posicao(codigo);
        return pos < 0 ? null : registros.get(pos);
    }

    /** SELECT * */
    public List<T> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(registros));
    }

    /** SELECT ... WHERE (condição) */
    public List<T> consultar(Predicate<T> condicao) {
        List<T> resultado = new ArrayList<>();
        for (T r : registros) {
            if (condicao.test(r)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public int quantidade() {
        return registros.size();
    }

    public String getNome() {
        return nome;
    }

    private int posicao(int codigo) {
        for (int i = 0; i < registros.size(); i++) {
            if (registros.get(i).getCodigo() == codigo) {
                return i;
            }
        }
        return -1;
    }
}
