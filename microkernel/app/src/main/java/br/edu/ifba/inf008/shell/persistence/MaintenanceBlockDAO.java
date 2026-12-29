/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.shell.model.MaintenanceBlock;
import java.time.Instant;
import java.util.List;

public interface MaintenanceBlockDAO {
    List<MaintenanceBlock> findByUnitIdOverlapping(Long unitId, Instant startAt, Instant endAt);
    MaintenanceBlock save(MaintenanceBlock block);
}