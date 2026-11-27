package cabenobolso.persistence;

import cabenobolso.model.Planejamento;
import java.io.File;

/**
 * Contrato de persistência. O controlador depende só desta interface, então
 * trocar o arquivo por outro meio de armazenamento não exige mexer nele.
 */
public interface RepositorioPlanejamento {

    void salvar(Planejamento planejamento, File destino) throws PersistenciaException;

    Planejamento carregar(File origem) throws PersistenciaException;
}
