/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces.records;

import br.edu.ifba.inf008.interfaces.ReservationStatus;

import java.time.Instant;

public record ReservationView(
        Long id,
        Long requesterId,
        String requesterName,
        Long equipmentUnitId,
        String assetTag,
        Instant startAt,
        Instant endAt,
        ReservationStatus status
) {
}
