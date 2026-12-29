/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.service;

import br.edu.ifba.inf008.shell.model.EquipmentUnit;
import br.edu.ifba.inf008.shell.model.Requester;
import br.edu.ifba.inf008.shell.model.Reservation;
import br.edu.ifba.inf008.shell.persistence.EquipmentTypeDAO;
import br.edu.ifba.inf008.shell.persistence.EquipmentUnitDAO;
import br.edu.ifba.inf008.shell.persistence.RequesterDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaEquipmentTypeDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaEquipmentUnitDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaRequesterDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaReservationDAO;
import br.edu.ifba.inf008.interfaces.exceptions.ConflictException;
import br.edu.ifba.inf008.interfaces.exceptions.DomainException;
import br.edu.ifba.inf008.interfaces.records.EquipmentTypeView;
import br.edu.ifba.inf008.interfaces.records.EquipmentUnitView;
import br.edu.ifba.inf008.interfaces.IReservationService;
import br.edu.ifba.inf008.interfaces.IOccupancy;
import br.edu.ifba.inf008.interfaces.records.RequesterView;
import br.edu.ifba.inf008.interfaces.records.ReservationView;
import br.edu.ifba.inf008.interfaces.TimeInterval;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReservationService implements IReservationService {

    private final EntityManagerFactory emf;
    private final OccupancyService occupancyService;

    public ReservationService(EntityManagerFactory emf, OccupancyService occupancyService) {
        this.emf = Objects.requireNonNull(emf, "emf must not be null");
        this.occupancyService = Objects.requireNonNull(occupancyService, "occupancyService must not be null");
    }

    @Override
    public List<EquipmentTypeView> listEquipmentTypes() {
        try (EntityManager em = emf.createEntityManager()) {
            EquipmentTypeDAO dao = new JpaEquipmentTypeDAO(em);
            return dao.findAllOrdered().stream()
                    .map(t -> new EquipmentTypeView(t.getId(), t.getCode(), t.getName()))
                    .toList();
        }
    }

    @Override
    public List<RequesterView> listRequesters() {
        try (EntityManager em = emf.createEntityManager()) {
            RequesterDAO dao = new JpaRequesterDAO(em);
            return dao.findAllOrdered().stream()
                    .map(r -> new RequesterView(r.getId(), r.getDisplayName()))
                    .toList();
        }
    }

    @Override
    public List<EquipmentUnitView> listAvailableUnits(Long equipmentTypeId, TimeInterval period) {
        Objects.requireNonNull(equipmentTypeId, "equipmentTypeId must not be null");
        Objects.requireNonNull(period, "period must not be null");

        try (EntityManager em = emf.createEntityManager()) {
            EquipmentUnitDAO unitDao = new JpaEquipmentUnitDAO(em);

            List<EquipmentUnit> units = unitDao.findByTypeId(equipmentTypeId);
            List<EquipmentUnitView> available = new ArrayList<>();

            for (EquipmentUnit unit : units) {
                List<IOccupancy> occupancies = occupancyService.collectOccupancies(em, unit.getId(), period);
                boolean blocked = occupancies.stream().anyMatch(occ -> occ.blocks(period));
                if (!blocked) {
                    available.add(new EquipmentUnitView(unit.getId(), unit.getEquipmentType().getId(), unit.getAssetTag()));
                }
            }
            return available;
        }
    }

    @Override
    public ReservationView reserve(Long requesterId, Long unitId, TimeInterval period) {
        Objects.requireNonNull(requesterId, "requesterId must not be null");
        Objects.requireNonNull(unitId, "unitId must not be null");
        TimeInterval futurePeriod = TimeInterval.futureOf(period.startAt(), period.endAt(), Instant.now());

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Requester requester = new JpaRequesterDAO(em).findById(requesterId)
                    .orElseThrow(() -> new DomainException("Requester not found."));
            EquipmentUnit unit = new JpaEquipmentUnitDAO(em).findById(unitId)
                    .orElseThrow(() -> new DomainException("Equipment unit not found."));

            List<IOccupancy> occupancies = occupancyService.collectOccupancies(em, unitId, futurePeriod);
            for (IOccupancy occupancy : occupancies) {
                if (occupancy.blocks(futurePeriod)) {
                    throw new ConflictException("Equipment unit is blocked or already reserved for this period.");
                }
            }

            Reservation saved = new JpaReservationDAO(em).save(new Reservation(requester, unit, futurePeriod));
            tx.commit();
            return toView(saved);
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    private static ReservationView toView(Reservation r) {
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