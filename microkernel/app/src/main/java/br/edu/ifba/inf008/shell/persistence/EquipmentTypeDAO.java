/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.shell.model.EquipmentType;
import java.util.List;
import java.util.Optional;

public interface EquipmentTypeDAO {
    Optional<EquipmentType> findById(Long id);
    List<EquipmentType> findAllOrdered();
}