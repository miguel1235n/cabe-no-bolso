package cabenobolso.view;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.TableColumn;

/** Utilitário de visão: dimensiona as colunas pelo conteúdo para que nada fique cortado. */
final class Tabelas {

    private Tabelas() {
    }

    static void ajustarColunas(JTable tabela) {
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        for (int c = 0; c < tabela.getColumnCount(); c++) {
            TableColumn coluna = tabela.getColumnModel().getColumn(c);
            Component cabecalho = tabela.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(tabela, coluna.getHeaderValue(), false, false, -1, c);
            int largura = cabecalho.getPreferredSize().width;
            for (int l = 0; l < tabela.getRowCount(); l++) {
                Component celula = tabela.prepareRenderer(tabela.getCellRenderer(l, c), l, c);
                largura = Math.max(largura, celula.getPreferredSize().width);
            }
            coluna.setPreferredWidth(largura + 28);
        }
    }
}
