/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.service;

import br.edu.ifba.inf008.shell.persistence.MaintenanceBlockDAO;
import br.edu.ifba.inf008.shell.persistence.ReservationDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaMaintenanceBlockDAO;
import br.edu.ifba.inf008.shell.persistence.jpa.JpaReservationDAO;
import br.edu.ifba.inf008.interfaces.IOccupancyService;
import br.edu.ifba.inf008.interfaces.IOccupancy;
import br.edu.ifba.inf008.interfaces.TimeInterval;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class OccupancyService implements IOccupancyService {

    private final Supplier<EntityManager> emSupplier;

    public OccupancyService(EntityManagerFactory emf) {
        Objects.requireNonNull(emf, "emf must not be null");
        this.emSupplier = emf::createEntityManager;
    }

    @Override
    public List<IOccupancy> findOccupancies(Long unitId, TimeInterval period) {
        Objects.requireNonNull(unitId, "unitId must not be null");
        Objects.requireNonNull(period, "period must not be null");

        try (EntityManager em = emSupplier.get()) {
           return collectOccupancies(em, unitId, period);
        }
    }

    List<IOccupancy> collectOccupancies(EntityManager em, Long unitId, TimeInterval period) {
        Objects.requireNonNull(em, "em must not be null");
        Objects.requireNonNull(unitId, "unitId must not be null");
        Objects.requireNonNull(period, "period must not be null");

        ReservationDAO reservationDao = new JpaReservationDAO(em);
        MaintenanceBlockDAO blockDao = new JpaMaintenanceBlockDAO(em);

        List<IOccupancy> occupancies = new ArrayList<>();
        occupancies.addAll(reservationDao.findByUnitIdOverlapping(unitId, period));
        occupancies.addAll(blockDao.findByUnitIdOverlapping(unitId, period));
        return List.copyOf(occupancies);
    }
}