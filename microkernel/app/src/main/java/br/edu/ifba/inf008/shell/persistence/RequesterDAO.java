/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.shell.model.Requester;
import java.util.List;
import java.util.Optional;

public interface RequesterDAO {
    Optional<Requester> findById(Long id);
    List<Requester> findAllOrdered();
}