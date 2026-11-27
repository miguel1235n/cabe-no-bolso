package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Resumo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Aba de resumo: despesas, custo total, total individual e situação de cada pessoa. */
class PainelResumo extends JPanel {

    private final PlanejamentoController controlador;
    private final JLabel rotuloTotal = new JLabel(" ");
    private final JTable tabelaDespesas = new JTable();
    private final JTable tabelaParticipantes = new JTable();

    PainelResumo(PlanejamentoController controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        rotuloTotal.setFont(rotuloTotal.getFont().deriveFont(Font.BOLD, 16f));
        add(rotuloTotal, BorderLayout.NORTH);

        tabelaDespesas.setRowHeight(24);
        tabelaParticipantes.setRowHeight(26);
        JPanel centro = new JPanel(new GridLayout(2, 1, 8, 8));
        JScrollPane scrollDespesas = new JScrollPane(tabelaDespesas);
        scrollDespesas.setBorder(BorderFactory.createTitledBorder("Despesas"));
        JScrollPane scrollParticipantes = new JScrollPane(tabelaParticipantes);
        scrollParticipantes.setBorder(BorderFactory.createTitledBorder("Quanto cada participante paga"));
        centro.add(scrollDespesas);
        centro.add(scrollParticipantes);
        add(centro, BorderLayout.CENTER);

        JLabel nota = new JLabel("Total igual ao orçamento conta como dentro do limite. "
                + "Planejamentos acima do limite podem ser salvos para revisão (menu Arquivo).");
        add(nota, BorderLayout.SOUTH);
    }

    void atualizar() {
        Resumo resumo = controlador.resumo();
        rotuloTotal.setText("Custo total do planejamento: " + Dinheiro.formatar(resumo.getCustoTotal()));

        DefaultTableModel despesas = modeloSomenteLeitura(
                new Object[]{"Despesa", "Tipo", "Valor informado", "Custo total"});
        for (Despesa d : resumo.getDespesas()) {
            despesas.addRow(new Object[]{d.getDescricao(), d.getTipo(),
                Dinheiro.formatar(d.getValor()), Dinheiro.formatar(d.custoTotal())});
        }
        tabelaDespesas.setModel(despesas);
        Tabelas.ajustarColunas(tabelaDespesas);

        List<Object> colunas = new ArrayList<>();
        colunas.add("Participante");
        colunas.add("Orçamento");
        for (Despesa d : resumo.getDespesas()) {
            colunas.add(d.getDescricao());
        }
        colunas.add("Total");
        colunas.add("Situação");
        DefaultTableModel participantes = modeloSomenteLeitura(colunas.toArray());
        for (Resumo.Linha l : resumo.getParticipantes()) {
            List<Object> linha = new ArrayList<>();
            linha.add(l.getNome());
            linha.add(Dinheiro.formatar(l.getOrcamento()));
            for (Despesa d : resumo.getDespesas()) {
                linha.add(Dinheiro.formatar(l.valorNaDespesa(d.getId())));
            }
            linha.add(Dinheiro.formatar(l.getTotal()));
            linha.add(l.situacao());
            participantes.addRow(linha.toArray());
        }
        tabelaParticipantes.setModel(participantes);
        tabelaParticipantes.setDefaultRenderer(Object.class, new RenderizadorSituacao());
        Tabelas.ajustarColunas(tabelaParticipantes);
    }

    private DefaultTableModel modeloSomenteLeitura(Object[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    /** Pinta a linha de vermelho quando a pessoa excede o orçamento e de verde quando não. */
    private static class RenderizadorSituacao extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                       boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionada, foco, linha, coluna);
            String situacao = String.valueOf(tabela.getValueAt(linha, tabela.getColumnCount() - 1));
            boolean excede = situacao.startsWith("Excede");
            if (!selecionada) {
                setForeground(excede ? new Color(0xB00020) : new Color(0x1B5E20));
            }
            setHorizontalAlignment(coluna == 0 || coluna == tabela.getColumnCount() - 1
                    ? SwingConstants.LEFT : SwingConstants.RIGHT);
            return this;
        }
    }
}
