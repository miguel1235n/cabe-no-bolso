package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.ResultadoSimulacao;
import cabenobolso.model.Resumo;
import cabenobolso.model.ValidacaoException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Aba do objetivo extra: simulador de alternativas (não altera o planejamento original). */
class PainelSimulador extends JPanel {

    private final PlanejamentoController controlador;
    private final JanelaPrincipal janela;
    private final JLabel manchete = new JLabel("Marque despesas como essenciais ou opcionais na aba Despesas e clique em Simular.");
    private final JTable tabelaDespesas = new JTable();
    private final JTable tabelaTotais = new JTable();

    PainelSimulador(PlanejamentoController controlador, JanelaPrincipal janela) {
        this.controlador = controlador;
        this.janela = janela;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topo = new JPanel(new BorderLayout(8, 8));
        JPanel botao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton simular = new JButton("Simular alternativas");
        simular.addActionListener(e -> simular());
        botao.add(simular);
        topo.add(botao, BorderLayout.NORTH);
        manchete.setFont(manchete.getFont().deriveFont(Font.BOLD, 14f));
        topo.add(manchete, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        tabelaDespesas.setRowHeight(24);
        tabelaTotais.setRowHeight(24);
        JPanel centro = new JPanel(new GridLayout(1, 2, 8, 8));
        JScrollPane s1 = new JScrollPane(tabelaDespesas);
        s1.setBorder(BorderFactory.createTitledBorder("Despesas mantidas e retiradas"));
        JScrollPane s2 = new JScrollPane(tabelaTotais);
        s2.setBorder(BorderFactory.createTitledBorder("Totais antes e depois"));
        centro.add(s1);
        centro.add(s2);
        add(centro, BorderLayout.CENTER);
    }

    void simular() {
        try {
            ResultadoSimulacao r = controlador.simular();
            mostrar(r);
        } catch (ValidacaoException ex) {
            janela.erro(ex.getMessage());
        }
    }

    private void mostrar(ResultadoSimulacao r) {
        Resumo original = controlador.resumo();

        DefaultTableModel despesas = somenteLeitura(new Object[]{"Despesa", "Classe", "Situação"});
        for (Despesa d : r.getMantidas()) {
            despesas.addRow(new Object[]{d.getDescricao(), classe(d), "Mantida"});
        }
        for (Despesa d : r.getRetiradas()) {
            despesas.addRow(new Object[]{d.getDescricao(), classe(d),
                r.isViavel() ? "Retirada" : "Não avaliada (sem solução)"});
        }
        tabelaDespesas.setModel(despesas);
        Tabelas.ajustarColunas(tabelaDespesas);

        DefaultTableModel totais = somenteLeitura(new Object[]{"Participante", "Orçamento", "Antes", "Depois", "Excesso nas essenciais"});
        for (Participante p : controlador.participantes()) {
            Resumo.Linha antes = original.doParticipante(p.getCodigo());
            Long excesso = r.getExcessosEssenciais().get(p.getCodigo());
            totais.addRow(new Object[]{p.getNome(), Dinheiro.formatar(p.getOrcamento()),
                Dinheiro.formatar(antes.getTotal()),
                r.isViavel() ? Dinheiro.formatar(r.getTotaisNovos().get(p.getCodigo())) : "-",
                excesso == null ? "-" : Dinheiro.formatar(excesso)});
        }
        tabelaTotais.setModel(totais);
        Tabelas.ajustarColunas(tabelaTotais);

        if (r.isViavel()) {
            manchete.setText("Solução encontrada. Prioridade total mantida: " + r.getPrioridadeTotal()
                    + ". Novo custo total: " + Dinheiro.formatar(r.getCustoTotal())
                    + " (antes: " + Dinheiro.formatar(original.getCustoTotal()) + ").");
        } else {
            manchete.setText("Sem solução: as despesas essenciais já ultrapassam o orçamento de pelo menos um participante.");
        }
    }

    private String classe(Despesa d) {
        return d.isEssencial() ? "Essencial" : "Opcional (prioridade " + d.getPrioridade() + ")";
    }

    private DefaultTableModel somenteLeitura(Object[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    /** Ao mudar o planejamento, o resultado antigo deixa de valer e é limpo. */
    void atualizar() {
        manchete.setText("Marque despesas como essenciais ou opcionais na aba Despesas e clique em Simular.");
        tabelaDespesas.setModel(somenteLeitura(new Object[]{"Despesa", "Classe", "Situação"}));
        tabelaTotais.setModel(somenteLeitura(new Object[]{"Participante", "Orçamento", "Antes", "Depois", "Excesso nas essenciais"}));
    }
}
