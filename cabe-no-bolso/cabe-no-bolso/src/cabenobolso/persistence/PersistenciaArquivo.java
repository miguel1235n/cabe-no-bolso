package cabenobolso.persistence;

import cabenobolso.model.Planejamento;
import cabenobolso.model.ValidacaoException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Implementa a persistência por serialização de objetos em arquivo local.
 *
 * Ao salvar, grava primeiro em um arquivo temporário e só depois substitui o
 * destino, para que uma falha no meio da gravação não destrua o arquivo antigo.
 * Os fluxos são fechados com try-with-resources.
 */
public class PersistenciaArquivo implements RepositorioPlanejamento {

    @Override
    public void salvar(Planejamento planejamento, File destino) throws PersistenciaException {
        if (planejamento == null || destino == null) {
            throw new PersistenciaException("Nada para salvar: planejamento ou arquivo não informado.");
        }
        File temporario = new File(destino.getPath() + ".tmp");
        try {
            try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(temporario))) {
                saida.writeObject(planejamento);
            }
            Files.move(temporario.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            temporario.delete();
            throw new PersistenciaException("Não foi possível salvar o arquivo " + destino.getName()
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Planejamento carregar(File origem) throws PersistenciaException {
        if (origem == null || !origem.isFile()) {
            throw new PersistenciaException("Arquivo não encontrado: "
                    + (origem == null ? "(nenhum)" : origem.getPath()));
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(origem))) {
            Object lido = entrada.readObject();
            if (!(lido instanceof Planejamento)) {
                throw new PersistenciaException("O arquivo " + origem.getName()
                        + " não contém um planejamento do Cabe no bolso.");
            }
            Planejamento planejamento = (Planejamento) lido;
            planejamento.verificarIntegridade();
            return planejamento;
        } catch (FileNotFoundException e) {
            throw new PersistenciaException("Arquivo não encontrado: " + origem.getPath(), e);
        } catch (ValidacaoException e) {
            throw new PersistenciaException("Arquivo inconsistente: " + e.getMessage(), e);
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("O arquivo " + origem.getName()
                    + " é inválido ou está corrompido.", e);
        }
    }
}
