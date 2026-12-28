package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.interfaces.TimeInterval;
import br.edu.ifba.inf008.shell.model.EquipmentUnit;
import br.edu.ifba.inf008.shell.model.MaintenanceBlock;

public interface MaintenanceBlockDAO {
    MaintenanceBlock blockUnitForMaintenance(EquipmentUnit unit, String reason, TimeInterval interval);
}
