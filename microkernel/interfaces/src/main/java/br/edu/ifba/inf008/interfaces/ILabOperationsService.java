/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

import br.edu.ifba.inf008.interfaces.records.MaintenanceBlockView;
import br.edu.ifba.inf008.interfaces.records.ReservationView;

import java.time.Instant;
import java.util.List;

public interface ILabOperationsService {
    List<ReservationView> listReservationsByRequester(Long requesterId);
    ReservationView cancelReservation(Long reservationId, Instant now);
    MaintenanceBlockView blockUnit(String assetTag, String reason, TimeInterval period);
}
