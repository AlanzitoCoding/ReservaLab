/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces.records;

import java.time.Instant;

public record MaintenanceBlockView(
        Long id,
        Long equipmentUnitId,
        String assetTag,
        String reason,
        Instant startAt,
        Instant endAt
) {
}
