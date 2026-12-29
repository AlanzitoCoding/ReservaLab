/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

import br.edu.ifba.inf008.interfaces.records.EquipmentTypeView;
import br.edu.ifba.inf008.interfaces.records.EquipmentUnitView;

import java.util.List;

public interface IReservationService {
    List<EquipmentTypeView> listEquipmentTypes();
    List<EquipmentUnitView> listAvailableUnits(Long equipmentTypeId, TimeInterval period);
}
