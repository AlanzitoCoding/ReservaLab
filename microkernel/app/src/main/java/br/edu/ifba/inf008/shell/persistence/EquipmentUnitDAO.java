/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.shell.model.EquipmentUnit;
import java.util.List;
import java.util.Optional;

public interface EquipmentUnitDAO {
    Optional<EquipmentUnit> findById(Long id);
    List<EquipmentUnit> findByTypeId(Long equipmentTypeId);
    Optional<EquipmentUnit> findByAssetTag(String assetTag);
}