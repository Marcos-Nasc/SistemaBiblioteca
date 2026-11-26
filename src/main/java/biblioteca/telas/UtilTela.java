package biblioteca.telas;

import biblioteca.modelo.Entidade;
import java.awt.Component;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Métodos auxiliares usados por todas as telas.
 *
 * O método {@link #preencherTabela} é um exemplo de polimorfismo: ele recebe
 * uma lista de qualquer subclasse de Entidade e chama toLinhaTabela(); cada
 * classe (Livro, Leitor, Empréstimo) responde do seu próprio jeito.
 *
 * @author Marcos Paulo do Nascimento Correia
 */
public final class UtilTela {

    private UtilTela() {
    }

    /** Limpa a JTable e insere uma linha para cada registro da lista. */
    public static void preencherTabela(JTable tabela, List<? extends Entidade> registros) {
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        modelo.setRowCount(0);
        for (Entidade e : registros) {
            modelo.addRow(e.toLinhaTabela());
        }
    }

    /** Define a largura das colunas e permite selecionar só uma linha por vez. */
    public static void configurarTabela(JTable tabela, int... larguras) {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setRowHeight(22);
        for (int i = 0; i < larguras.length && i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }

    /** Código (coluna 0) da linha selecionada, ou -1 se nada estiver selecionado. */
    public static int codigoSelecionado(JTable tabela) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return -1;
        }
        return (Integer) tabela.getModel().getValueAt(tabela.convertRowIndexToModel(linha), 0);
    }

    public static void informar(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void avisar(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
