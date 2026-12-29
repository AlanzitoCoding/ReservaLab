/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.shell.model.Reservation;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ReservationDAO {
    Optional<Reservation> findById(Long id);
    Optional<Reservation> findByIdWithDetails(Long id);
    List<Reservation> findByRequesterIdWithDetails(Long requesterId);
    List<Reservation> findByUnitIdOverlapping(Long unitId, Instant startAt, Instant endAt);
    Reservation save(Reservation reservation);
    Reservation update(Reservation reservation);
}