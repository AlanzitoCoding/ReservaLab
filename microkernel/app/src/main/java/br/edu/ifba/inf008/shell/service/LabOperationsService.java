/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.service;

import br.edu.ifba.inf008.shell.core.PluginController;
import br.edu.ifba.inf008.shell.model.EquipmentUnit;
import br.edu.ifba.inf008.shell.model.MaintenanceBlock;
import br.edu.ifba.inf008.shell.model.Reservation;
import br.edu.ifba.inf008.shell.persistence.MaintenanceBlockDAO;
import br.edu.ifba.inf008.shell.persistence.ReservationDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaEquipmentUnitDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaMaintenanceBlockDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaReservationDAO;
import br.edu.ifba.inf008.interfaces.exceptions.ConflictException;
import br.edu.ifba.inf008.interfaces.exceptions.DomainException;
import br.edu.ifba.inf008.interfaces.ILabOperationsService;
import br.edu.ifba.inf008.interfaces.records.MaintenanceBlockView;
import br.edu.ifba.inf008.interfaces.IOccupancy;
import br.edu.ifba.inf008.interfaces.records.ReservationView;
import br.edu.ifba.inf008.interfaces.TimeInterval;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.io.Console;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LabOperationsService implements ILabOperationsService {

    private final EntityManagerFactory emf;
    private final OccupancyService occupancyService;

    public LabOperationsService(EntityManagerFactory emf, OccupancyService occupancyService) {
        this.emf = Objects.requireNonNull(emf, "emf must not be null");
        this.occupancyService = Objects.requireNonNull(occupancyService, "occupancyService must not be null");
    }

    @Override
    public List<ReservationView> listReservationsByRequester(Long requesterId) {
        Objects.requireNonNull(requesterId, "requesterId must not be null");
        try (EntityManager em = emf.createEntityManager()) {
            ReservationDAO dao = new JpaReservationDAO(em);
            return dao.findByRequesterIdWithDetails(requesterId).stream()
                    .map(ReservationServiceImpl_Mapper::toReservationView)
                    .toList();
        }
    }

    @Override
    public ReservationView cancelReservation(Long reservationId, Instant now) {
        Objects.requireNonNull(reservationId, "reservationId must not be null");
        Instant referenceTime = Objects.requireNonNull(now, "now must not be null");

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ReservationDAO dao = new JpaReservationDAO(em);
            Reservation reservation = dao.findByIdWithDetails(reservationId)
                    .orElseThrow(() -> new DomainException("Reservation not found."));

            reservation.cancel(referenceTime);
            Reservation updated = dao.update(reservation);
            tx.commit();
            return ReservationServiceImpl_Mapper.toReservationView(updated);
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    @Override
    public MaintenanceBlockView blockUnit(String assetTag, String reason, TimeInterval period) {
        Objects.requireNonNull(assetTag, "assetTag must not be null");
        Objects.requireNonNull(period, "period must not be null");
        if (reason == null || reason.isBlank()) {
            throw new DomainException("Maintenance reason must not be blank.");
        }
        TimeInterval futurePeriod = TimeInterval.futureOf(period.startAt(), period.endAt(), Instant.now());

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            EquipmentUnit unit = new JpaEquipmentUnitDAO(em).findByAssetTag(assetTag)
                    .orElseThrow(() -> new DomainException("Equipment unit not found."));

            MaintenanceBlockDAO blockDao = new JpaMaintenanceBlockDAO(em);

            List<IOccupancy> occupancies = occupancyService.collectOccupancies(em, unit.getId(), period);
            for (IOccupancy occupancy : occupancies) {
                if (occupancy.blocks(futurePeriod)) {
                    throw new ConflictException("Cannot block unit: overlapping reservation or maintenance block exists.");
                }
            }

            MaintenanceBlock saved = blockDao.save(new MaintenanceBlock(unit, reason.trim(), futurePeriod));
            tx.commit();
            System.out.println(saved);

            return new MaintenanceBlockView(
                    saved.getId(),
                    unit.getId(),
                    unit.getAssetTag(),
                    saved.getReason(),
                    saved.getStartAt(),
                    saved.getEndAt()
            );
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    private static final class ReservationServiceImpl_Mapper {
        static ReservationView toReservationView(Reservation r) {
            return new ReservationView(
                    r.getId(),
                    r.getRequester().getId(),
                    r.getRequester().getDisplayName(),
                    r.getEquipmentUnit().getId(),
                    r.getEquipmentUnit().getAssetTag(),
                    r.getStartAt(),
                    r.getEndAt(),
                    r.getStatus()
            );
        }
    }
}