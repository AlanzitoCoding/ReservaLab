/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.interfaces.TimeInterval;
import br.edu.ifba.inf008.shell.model.Reservation;
import java.util.List;
import java.util.Optional;

public interface ReservationDAO {
    Optional<Reservation> findById(Long id);
    Optional<Reservation> findByIdWithDetails(Long id);
    List<Reservation> findByRequesterIdWithDetails(Long requesterId);
    List<Reservation> findByUnitIdOverlapping(Long unitId, TimeInterval period);
    Reservation save(Reservation reservation);
    Reservation update(Reservation reservation);
}