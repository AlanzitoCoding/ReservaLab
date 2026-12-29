/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence.jpa;

import br.edu.ifba.inf008.shell.model.MaintenanceBlock;
import br.edu.ifba.inf008.shell.persistence.MaintenanceBlockDAO;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;

public class JpaMaintenanceBlockDAO implements MaintenanceBlockDAO {

    private final EntityManager em;

    public JpaMaintenanceBlockDAO(EntityManager em) {
        this.em = em;
    }

    @Override
    public List<MaintenanceBlock> findByUnitIdOverlapping(Long unitId, Instant startAt, Instant endAt) {
        return em.createQuery(
                        "SELECT m FROM MaintenanceBlock m " +
                                "WHERE m.equipmentUnit.id = :unitId " +
                                "AND m.startAt < :endAt AND m.endAt > :startAt",
                        MaintenanceBlock.class
                )
                .setParameter("unitId", unitId)
                .setParameter("startAt", startAt)
                .setParameter("endAt", endAt)
                .getResultList();
    }

    @Override
    public MaintenanceBlock save(MaintenanceBlock block) {
        em.persist(block);
        return block;
    }
}