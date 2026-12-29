/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.interfaces.TimeInterval;
import br.edu.ifba.inf008.shell.model.MaintenanceBlock;
import java.util.List;

public interface MaintenanceBlockDAO {
    List<MaintenanceBlock> findByUnitIdOverlapping(Long unitId, TimeInterval period);
    MaintenanceBlock save(MaintenanceBlock block);
}