package cabenobolso.view;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.CasoReferencia;
import cabenobolso.persistence.PersistenciaArquivo;
import cabenobolso.persistence.PersistenciaException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Janela principal: abas, menu de arquivo e barra de mensagens. */
public class JanelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PlanejamentoController controlador;
    private final PainelParticipantes painelParticipantes;
    private final PainelDespesas painelDespesas;
    private final PainelResumo painelResumo;
    private final PainelSimulador painelSimulador;
    private final JTabbedPane abas = new JTabbedPane();
    private final JLabel barraStatus = new JLabel(" Pronto.");
    private File arquivoAtual;

    public JanelaPrincipal(PlanejamentoController controlador) {
        super("Cabe no bolso - Planejador de despesas compartilhadas");
        this.controlador = controlador;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        painelParticipantes = new PainelParticipantes(controlador, this);
        painelDespesas = new PainelDespesas(controlador, this);
        painelResumo = new PainelResumo(controlador);
        painelSimulador = new PainelSimulador(controlador, this);
        abas.addTab("Participantes", painelParticipantes);
        abas.addTab("Despesas", painelDespesas);
        abas.addTab("Resumo", painelResumo);
        abas.addTab("Simulador (extra)", painelSimulador);
        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() == painelResumo) {
                painelResumo.atualizar();
            }
        });
        add(abas, BorderLayout.CENTER);

        barraStatus.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(barraStatus, BorderLayout.SOUTH);
        setJMenuBar(criarMenu());
        setSize(1020, 660);
        setLocationRelativeTo(null);
        atualizarTudo();
    }

    private JMenuBar criarMenu() {
        JMenu arquivo = new JMenu("Arquivo");
        JMenuItem novo = new JMenuItem("Novo planejamento vazio");
        JMenuItem abrir = new JMenuItem("Abrir...");
        JMenuItem salvar = new JMenuItem("Salvar...");
        JMenuItem exemploTurma = new JMenuItem("Carregar caso de referência (passeio da turma)");
        JMenuItem exemploEquipe = new JMenuItem("Carregar cenário próprio (dia de praia)");
        JMenuItem sair = new JMenuItem("Sair");
        novo.addActionListener(e -> novo());
        abrir.addActionListener(e -> abrir());
        salvar.addActionListener(e -> salvar());
        exemploTurma.addActionListener(e -> {
            controlador.usarPlanejamento(CasoReferencia.passeioDaTurma());
            sucesso("Caso de referência carregado.");
            atualizarTudo();
        });
        exemploEquipe.addActionListener(e -> {
            controlador.usarPlanejamento(CasoReferencia.diaDePraia());
            sucesso("Cenário próprio carregado.");
            atualizarTudo();
        });
        sair.addActionListener(e -> dispose());
        arquivo.add(novo);
        arquivo.add(abrir);
        arquivo.add(salvar);
        arquivo.addSeparator();
        arquivo.add(exemploTurma);
        arquivo.add(exemploEquipe);
        arquivo.addSeparator();
        arquivo.add(sair);
        JMenuBar barra = new JMenuBar();
        barra.add(arquivo);
        return barra;
    }

    private void novo() {
        controlador.novoPlanejamento();
        arquivoAtual = null;
        sucesso("Planejamento vazio iniciado.");
        atualizarTudo();
    }

    private void abrir() {
        JFileChooser escolha = seletor();
        if (escolha.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            controlador.carregar(escolha.getSelectedFile());
            arquivoAtual = escolha.getSelectedFile();
            sucesso("Planejamento carregado de " + arquivoAtual.getName() + ".");
        } catch (PersistenciaException ex) {
            erro(ex.getMessage() + "\nO planejamento atual foi mantido.");
        }
        atualizarTudo();
    }

    private void salvar() {
        JFileChooser escolha = seletor();
        if (arquivoAtual != null) {
            escolha.setSelectedFile(arquivoAtual);
        } else {
            escolha.setSelectedFile(new File("planejamento.cnb"));
        }
        if (escolha.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = escolha.getSelectedFile();
        if (!destino.getName().contains(".")) {
            destino = new File(destino.getPath() + ".cnb");
        }
        try {
            controlador.salvar(destino);
            arquivoAtual = destino;
            sucesso("Planejamento salvo em " + destino.getName() + ".");
        } catch (PersistenciaException ex) {
            erro(ex.getMessage());
        }
    }

    private JFileChooser seletor() {
        JFileChooser escolha = new JFileChooser(new File("."));
        escolha.setFileFilter(new FileNameExtensionFilter("Planejamento Cabe no bolso (*.cnb)", "cnb"));
        return escolha;
    }

    public void atualizarTudo() {
        painelParticipantes.atualizar();
        painelDespesas.atualizar();
        painelResumo.atualizar();
        painelSimulador.atualizar();
    }

    void sucesso(String mensagem) {
        barraStatus.setForeground(new Color(0x1B5E20));
        barraStatus.setText(" " + mensagem);
    }

    void erro(String mensagem) {
        barraStatus.setForeground(new Color(0xB00020));
        barraStatus.setText(" " + mensagem.replace('\n', ' '));
        JOptionPane.showMessageDialog(this, mensagem, "Não foi possível concluir", JOptionPane.ERROR_MESSAGE);
    }

    public void selecionarAba(int indice) {
        abas.setSelectedIndex(indice);
    }

    /** Dispara o simulador, como se o usuário clicasse no botão (usado nas capturas de tela). */
    public void simularAlternativas() {
        painelSimulador.simular();
    }

    /** Ponto de entrada da aplicação. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception e) {
                // segue com o visual padrão
            }
            PlanejamentoController controlador = new PlanejamentoController(new PersistenciaArquivo());
            new JanelaPrincipal(controlador).setVisible(true);
        });
    }
}
