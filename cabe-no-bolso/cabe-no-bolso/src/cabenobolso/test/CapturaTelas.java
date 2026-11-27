package cabenobolso.test;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.CasoReferencia;
import cabenobolso.model.Planejamento;
import cabenobolso.model.TipoDespesa;
import cabenobolso.model.ValidacaoException;
import cabenobolso.persistence.PersistenciaArquivo;
import cabenobolso.view.JanelaPrincipal;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Collections;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Gera as capturas de tela usadas como evidência no relatório.
 * Precisa de um display (em servidor sem tela, use xvfb-run).
 *
 * Execução: xvfb-run -a java -cp out cabenobolso.test.CapturaTelas docs/evidencias
 */
public class CapturaTelas {

    private static Robot robo;
    private static JanelaPrincipal janela;
    private static PlanejamentoController controlador;
    private static File pasta;

    public static void main(String[] args) throws Exception {
        pasta = new File(args.length > 0 ? args[0] : "docs/evidencias");
        pasta.mkdirs();
        robo = new Robot();

        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception e) {
                // visual padrão
            }
            controlador = new PlanejamentoController(new PersistenciaArquivo());
            controlador.usarPlanejamento(CasoReferencia.passeioDaTurma());
            janela = new JanelaPrincipal(controlador);
            janela.setLocation(20, 20);
            janela.setVisible(true);
        });
        pausa();

        mostrar(0);
        foto("fig-participantes.png");

        mostrar(1);
        foto("fig-despesas.png");

        mostrar(2);
        foto("fig-resumo-referencia.png");

        // erro de validação: despesa sem participantes (diálogo sem bloquear a captura)
        mostrar(1);
        try {
            controlador.incluirDespesa("Lancha", "50,00", TipoDespesa.FIXA, Collections.<Integer>emptyList(), true, 0);
        } catch (ValidacaoException e) {
            final JDialog[] dialogo = new JDialog[1];
            SwingUtilities.invokeAndWait(() -> {
                JOptionPane painel = new JOptionPane(e.getMessage(), JOptionPane.ERROR_MESSAGE);
                dialogo[0] = painel.createDialog(janela, "Não foi possível concluir");
                dialogo[0].setModal(false);
                dialogo[0].setVisible(true);
            });
            pausa();
            foto("fig-erro-validacao.png");
            SwingUtilities.invokeAndWait(() -> dialogo[0].dispose());
        }

        // alteração de orçamento: Ana passa para 80,00
        SwingUtilities.invokeAndWait(() -> {
            try {
                controlador.alterarParticipante("1", "Ana", "80,00");
            } catch (ValidacaoException e) {
                throw new IllegalStateException(e);
            }
            janela.atualizarTudo();
        });
        mostrar(2);
        foto("fig-resumo-ana-80.png");

        // simulador, caso de referência
        SwingUtilities.invokeAndWait(() -> {
            controlador.usarPlanejamento(CasoReferencia.passeioDaTurma());
            janela.atualizarTudo();
            janela.selecionarAba(3);
            janela.simularAlternativas();
        });
        pausa();
        foto("fig-simulador-solucao.png");

        // simulador sem solução: Ana com 40,00
        SwingUtilities.invokeAndWait(() -> {
            Planejamento p = CasoReferencia.passeioDaTurma();
            try {
                p.alterarParticipante(1, "Ana", 4000);
            } catch (ValidacaoException e) {
                throw new IllegalStateException(e);
            }
            controlador.usarPlanejamento(p);
            janela.atualizarTudo();
            janela.selecionarAba(3);
            janela.simularAlternativas();
        });
        pausa();
        foto("fig-simulador-sem-solucao.png");

        // cenário próprio
        SwingUtilities.invokeAndWait(() -> {
            controlador.usarPlanejamento(CasoReferencia.diaDePraia());
            janela.atualizarTudo();
            janela.selecionarAba(2);
        });
        pausa();
        foto("fig-resumo-equipe.png");

        SwingUtilities.invokeAndWait(() -> janela.dispose());
        System.exit(0);
    }

    private static void mostrar(int aba) throws Exception {
        SwingUtilities.invokeAndWait(() -> janela.selecionarAba(aba));
        pausa();
    }

    private static void pausa() throws InterruptedException {
        Thread.sleep(500);
    }

    private static void foto(String nome) throws Exception {
        final Rectangle[] area = new Rectangle[1];
        SwingUtilities.invokeAndWait(() -> area[0] = janela.getBounds());
        BufferedImage imagem = robo.createScreenCapture(area[0]);
        ImageIO.write(imagem, "png", new File(pasta, nome));
        System.out.println("Capturada: " + nome + " (" + imagem.getWidth() + "x" + imagem.getHeight() + ")");
    }
}
