/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence.jpa;

import br.edu.ifba.inf008.shell.model.EquipmentUnit;
import br.edu.ifba.inf008.shell.persistence.EquipmentUnitDAO;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JpaEquipmentUnitDAO implements EquipmentUnitDAO {

    private final EntityManager em;

    public JpaEquipmentUnitDAO(EntityManager em) {
        this.em = Objects.requireNonNull(em, "em must not be null");
    }

    @Override
    public Optional<EquipmentUnit> findById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return em.createQuery(
            "SELECT u FROM EquipmentUnit u " +
                    "JOIN FETCH u.equipmentType " +
                    "WHERE u.id = :id",
            EquipmentUnit.class
        )
        .setParameter("id", id)
        .getResultStream()
        .findFirst();
    }

    @Override
    public List<EquipmentUnit> findByTypeId(Long equipmentTypeId) {
        Objects.requireNonNull(equipmentTypeId, "equipmentTypeId must not be null");
        return em.createQuery(
            "SELECT u FROM EquipmentUnit u " +
                    "JOIN FETCH u.equipmentType t " +
                    "WHERE t.id = :equipmentTypeId " +
                    "ORDER BY u.assetTag ASC",
            EquipmentUnit.class
        )
        .setParameter("equipmentTypeId", equipmentTypeId)
        .getResultList();
    }

    @Override
    public Optional<EquipmentUnit> findByAssetTag(String assetTag) {
        Objects.requireNonNull(assetTag, "assetTag must not be null");
        return em.createQuery(
            "SELECT u FROM EquipmentUnit u " +
                    "JOIN FETCH u.equipmentType " +
                    "WHERE u.assetTag = :assetTag",
            EquipmentUnit.class
        )
        .setParameter("assetTag", assetTag)
        .getResultStream()
        .findFirst();
    }
}