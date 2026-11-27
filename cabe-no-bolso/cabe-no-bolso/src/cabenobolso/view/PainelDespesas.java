package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.TipoDespesa;
import cabenobolso.model.ValidacaoException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** Aba de despesas: incluir, editar e excluir, escolhendo quem participa. */
class PainelDespesas extends JPanel {

    private final PlanejamentoController controlador;
    private final JanelaPrincipal janela;
    private final DefaultTableModel tabelaModelo = new DefaultTableModel(
            new Object[]{"Id", "Descrição", "Tipo", "Valor informado", "Participantes", "Custo total", "Classe", "Prioridade"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(tabelaModelo);
    private final JTextField campoDescricao = new JTextField(16);
    private final JTextField campoValor = new JTextField(9);
    private final JComboBox<TipoDespesa> comboTipo = new JComboBox<>(TipoDespesa.values());
    private final JCheckBox checkEssencial = new JCheckBox("Essencial", true);
    private final JSpinner spinnerPrioridade = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JPanel painelParticipantes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    private final Map<Integer, JCheckBox> marcas = new LinkedHashMap<>();
    private int idSelecionado = -1;

    PainelDespesas(PlanejamentoController controlador, JanelaPrincipal janela) {
        this.controlador = controlador;
        this.janela = janela;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                carregarSelecionada();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        spinnerPrioridade.setEnabled(false);
        checkEssencial.addActionListener(e -> spinnerPrioridade.setEnabled(!checkEssencial.isSelected()));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Dados da despesa"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; formulario.add(new JLabel("Descrição:"), c);
        c.gridx = 1; formulario.add(campoDescricao, c);
        c.gridx = 2; formulario.add(new JLabel("Valor (R$):"), c);
        c.gridx = 3; formulario.add(campoValor, c);
        c.gridx = 4; formulario.add(new JLabel("Tipo:"), c);
        c.gridx = 5; formulario.add(comboTipo, c);

        c.gridx = 0; c.gridy = 1; formulario.add(checkEssencial, c);
        c.gridx = 1; formulario.add(new JLabel("Prioridade (opcional):"), c);
        c.gridx = 2; formulario.add(spinnerPrioridade, c);

        c.gridx = 0; c.gridy = 2; formulario.add(new JLabel("Participantes:"), c);
        c.gridx = 1; c.gridwidth = 5; c.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(painelParticipantes, c);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton incluir = new JButton("Incluir");
        JButton salvarEdicao = new JButton("Salvar edição da selecionada");
        JButton excluir = new JButton("Excluir selecionada");
        JButton limpar = new JButton("Limpar campos");
        incluir.addActionListener(e -> incluir());
        salvarEdicao.addActionListener(e -> editar());
        excluir.addActionListener(e -> excluir());
        limpar.addActionListener(e -> limparCampos());
        botoes.add(incluir);
        botoes.add(salvarEdicao);
        botoes.add(excluir);
        botoes.add(limpar);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 6;
        formulario.add(botoes, c);

        add(formulario, BorderLayout.SOUTH);
    }

    private List<Integer> codigosMarcados() {
        List<Integer> codigos = new ArrayList<>();
        for (Map.Entry<Integer, JCheckBox> e : marcas.entrySet()) {
            if (e.getValue().isSelected()) {
                codigos.add(e.getKey());
            }
        }
        return codigos;
    }

    private int prioridade() {
        return (Integer) spinnerPrioridade.getValue();
    }

    private void incluir() {
        try {
            controlador.incluirDespesa(campoDescricao.getText(), campoValor.getText(),
                    (TipoDespesa) comboTipo.getSelectedItem(), codigosMarcados(),
                    checkEssencial.isSelected(), prioridade());
            limparCampos();
            janela.sucesso("Despesa incluída. Os totais foram recalculados.");
        } catch (ValidacaoException ex) {
            janela.erro(ex.getMessage());
        }
        janela.atualizarTudo();
    }

    private void editar() {
        if (idSelecionado < 0) {
            janela.erro("Selecione uma despesa na tabela para editar.");
            return;
        }
        try {
            controlador.editarDespesa(idSelecionado, campoDescricao.getText(), campoValor.getText(),
                    (TipoDespesa) comboTipo.getSelectedItem(), codigosMarcados(),
                    checkEssencial.isSelected(), prioridade());
            janela.sucesso("Despesa atualizada. Os totais foram recalculados.");
        } catch (ValidacaoException ex) {
            janela.erro(ex.getMessage());
        }
        janela.atualizarTudo();
    }

    private void excluir() {
        if (idSelecionado < 0) {
            janela.erro("Selecione uma despesa na tabela para excluir.");
            return;
        }
        try {
            controlador.excluirDespesa(idSelecionado);
            limparCampos();
            janela.sucesso("Despesa excluída. Os totais foram recalculados.");
        } catch (ValidacaoException ex) {
            janela.erro(ex.getMessage());
        }
        janela.atualizarTudo();
    }

    private void carregarSelecionada() {
        int id = Integer.parseInt(String.valueOf(tabelaModelo.getValueAt(tabela.getSelectedRow(), 0)));
        for (Despesa d : controlador.despesas()) {
            if (d.getId() == id) {
                idSelecionado = id;
                campoDescricao.setText(d.getDescricao());
                campoValor.setText(Dinheiro.formatar(d.getValor()).replace("R$ ", ""));
                comboTipo.setSelectedItem(d.getTipo());
                checkEssencial.setSelected(d.isEssencial());
                spinnerPrioridade.setEnabled(!d.isEssencial());
                spinnerPrioridade.setValue(Math.max(1, d.getPrioridade()));
                for (Map.Entry<Integer, JCheckBox> e : marcas.entrySet()) {
                    e.getValue().setSelected(d.getParticipantes().contains(e.getKey()));
                }
                return;
            }
        }
    }

    private void limparCampos() {
        idSelecionado = -1;
        campoDescricao.setText("");
        campoValor.setText("");
        comboTipo.setSelectedIndex(0);
        checkEssencial.setSelected(true);
        spinnerPrioridade.setEnabled(false);
        spinnerPrioridade.setValue(1);
        for (JCheckBox box : marcas.values()) {
            box.setSelected(false);
        }
        tabela.clearSelection();
    }

    void atualizar() {
        // reconstrói os checkboxes de participantes mantendo o que estava marcado
        List<Integer> marcados = codigosMarcados();
        marcas.clear();
        painelParticipantes.removeAll();
        for (Participante p : controlador.participantes()) {
            JCheckBox box = new JCheckBox(p.getNome() + " (" + p.getCodigo() + ")", marcados.contains(p.getCodigo()));
            marcas.put(p.getCodigo(), box);
            painelParticipantes.add(box);
        }
        painelParticipantes.revalidate();
        painelParticipantes.repaint();

        tabelaModelo.setRowCount(0);
        for (Despesa d : controlador.despesas()) {
            tabelaModelo.addRow(new Object[]{
                d.getId(), d.getDescricao(), d.getTipo(), Dinheiro.formatar(d.getValor()),
                nomes(d), Dinheiro.formatar(d.custoTotal()),
                d.isEssencial() ? "Essencial" : "Opcional", d.isEssencial() ? "-" : d.getPrioridade()});
        }
        Tabelas.ajustarColunas(tabela);
    }

    private String nomes(Despesa d) {
        StringBuilder sb = new StringBuilder();
        for (Participante p : controlador.participantes()) {
            if (d.getParticipantes().contains(p.getCodigo())) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(p.getNome());
            }
        }
        return sb.toString();
    }
}
