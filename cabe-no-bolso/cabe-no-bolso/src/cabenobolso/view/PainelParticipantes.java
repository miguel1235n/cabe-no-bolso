package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.ValidacaoException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Aba de cadastro, alteração e exclusão de participantes. */
class PainelParticipantes extends JPanel {

    private final PlanejamentoController controlador;
    private final JanelaPrincipal janela;
    private final DefaultTableModel tabelaModelo =
            new DefaultTableModel(new Object[]{"Código", "Nome", "Orçamento disponível"}, 0) {
                private static final long serialVersionUID = 1L;

                @Override
                public boolean isCellEditable(int linha, int coluna) {
                    return false;
                }
            };
    private final JTable tabela = new JTable(tabelaModelo);
    private final JTextField campoCodigo = new JTextField(6);
    private final JTextField campoNome = new JTextField(16);
    private final JTextField campoOrcamento = new JTextField(10);

    PainelParticipantes(PlanejamentoController controlador, JanelaPrincipal janela) {
        this.controlador = controlador;
        this.janela = janela;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                int linha = tabela.getSelectedRow();
                campoCodigo.setText(String.valueOf(tabelaModelo.getValueAt(linha, 0)));
                campoNome.setText(String.valueOf(tabelaModelo.getValueAt(linha, 1)));
                String texto = String.valueOf(tabelaModelo.getValueAt(linha, 2)).replace("R$ ", "");
                campoOrcamento.setText(texto);
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new BorderLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do participante"));
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        campos.add(new JLabel("Código:"));
        campos.add(campoCodigo);
        campos.add(new JLabel("Nome:"));
        campos.add(campoNome);
        campos.add(new JLabel("Orçamento (R$):"));
        campos.add(campoOrcamento);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        formulario.add(campos, BorderLayout.NORTH);
        formulario.add(botoes, BorderLayout.CENTER);

        JButton cadastrar = new JButton("Cadastrar");
        JButton alterar = new JButton("Alterar nome e orçamento");
        JButton excluir = new JButton("Excluir");
        JButton limpar = new JButton("Limpar campos");
        cadastrar.addActionListener(e -> cadastrar());
        alterar.addActionListener(e -> alterar());
        excluir.addActionListener(e -> excluir());
        limpar.addActionListener(e -> limparCampos());
        botoes.add(cadastrar);
        botoes.add(alterar);
        botoes.add(excluir);
        botoes.add(limpar);
        add(formulario, BorderLayout.SOUTH);
    }

    private void cadastrar() {
        try {
            controlador.cadastrarParticipante(campoCodigo.getText(), campoNome.getText(), campoOrcamento.getText());
            limparCampos();
            janela.sucesso("Participante cadastrado.");
        } catch (ValidacaoException ex) {
            janela.erro(ex.getMessage());
        }
        janela.atualizarTudo();
    }

    private void alterar() {
        try {
            controlador.alterarParticipante(campoCodigo.getText(), campoNome.getText(), campoOrcamento.getText());
            janela.sucesso("Participante atualizado. Os totais foram recalculados.");
        } catch (ValidacaoException ex) {
            janela.erro(ex.getMessage());
        }
        janela.atualizarTudo();
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            janela.erro("Selecione um participante na tabela para excluir.");
            return;
        }
        try {
            controlador.excluirParticipante(Integer.parseInt(String.valueOf(tabelaModelo.getValueAt(linha, 0))));
            limparCampos();
            janela.sucesso("Participante excluído.");
        } catch (ValidacaoException ex) {
            janela.erro(ex.getMessage());
        }
        janela.atualizarTudo();
    }

    private void limparCampos() {
        campoCodigo.setText("");
        campoNome.setText("");
        campoOrcamento.setText("");
        tabela.clearSelection();
    }

    void atualizar() {
        tabelaModelo.setRowCount(0);
        for (Participante p : controlador.participantes()) {
            tabelaModelo.addRow(new Object[]{p.getCodigo(), p.getNome(), Dinheiro.formatar(p.getOrcamento())});
        }
        Tabelas.ajustarColunas(tabela);
    }
}
