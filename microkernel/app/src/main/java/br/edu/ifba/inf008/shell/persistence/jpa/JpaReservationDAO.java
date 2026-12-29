/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence.jpa;

import br.edu.ifba.inf008.shell.model.Reservation;
import br.edu.ifba.inf008.shell.persistence.ReservationDAO;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class JpaReservationDAO implements ReservationDAO {

    private final EntityManager em;

    public JpaReservationDAO(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(em.find(Reservation.class, id));
    }

    @Override
    public Optional<Reservation> findByIdWithDetails(Long id) {
        return em.createQuery(
                        "SELECT r FROM Reservation r " +
                                "JOIN FETCH r.requester " +
                                "JOIN FETCH r.equipmentUnit u " +
                                "JOIN FETCH u.equipmentType " +
                                "WHERE r.id = :id",
                        Reservation.class
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    public List<Reservation> findByRequesterIdWithDetails(Long requesterId) {
        return em.createQuery(
                        "SELECT r FROM Reservation r " +
                                "JOIN FETCH r.requester " +
                                "JOIN FETCH r.equipmentUnit u " +
                                "JOIN FETCH u.equipmentType " +
                                "WHERE r.requester.id = :requesterId " +
                                "ORDER BY r.startAt DESC",
                        Reservation.class
                )
                .setParameter("requesterId", requesterId)
                .getResultList();
    }

    @Override
    public List<Reservation> findByUnitIdOverlapping(Long unitId, Instant startAt, Instant endAt) {
        return em.createQuery(
                        "SELECT r FROM Reservation r " +
                                "WHERE r.equipmentUnit.id = :unitId " +
                                "AND r.startAt < :endAt AND r.endAt > :startAt",
                        Reservation.class
                )
                .setParameter("unitId", unitId)
                .setParameter("startAt", startAt)
                .setParameter("endAt", endAt)
                .getResultList();
    }

    @Override
    public Reservation save(Reservation reservation) {
        em.persist(reservation);
        return reservation;
    }

    @Override
    public Reservation update(Reservation reservation) {
        return em.merge(reservation);
    }
}