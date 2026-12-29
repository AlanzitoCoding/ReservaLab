/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence.jpa;

import br.edu.ifba.inf008.shell.model.EquipmentType;
import br.edu.ifba.inf008.shell.persistence.EquipmentTypeDAO;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JpaEquipmentTypeDAO implements EquipmentTypeDAO {

    private final EntityManager em;

    public JpaEquipmentTypeDAO(EntityManager em) {
        this.em = Objects.requireNonNull(em, "em must not be null");
    }

    @Override
    public Optional<EquipmentType> findById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return Optional.ofNullable(em.find(EquipmentType.class, id));
    }

    @Override
    public List<EquipmentType> findAllOrdered() {
        return em.createQuery(
            "SELECT t FROM EquipmentType t ORDER BY t.name ASC",
            EquipmentType.class
        ).getResultList();
    }
}