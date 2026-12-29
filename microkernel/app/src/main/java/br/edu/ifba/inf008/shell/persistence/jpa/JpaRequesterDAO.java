/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.persistence.jpa;

import br.edu.ifba.inf008.shell.model.Requester;
import br.edu.ifba.inf008.shell.persistence.RequesterDAO;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JpaRequesterDAO implements RequesterDAO {

    private final EntityManager em;

    public JpaRequesterDAO(EntityManager em) {
        this.em = Objects.requireNonNull(em, "em must not be null");
    }

    @Override
    public Optional<Requester> findById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return Optional.ofNullable(em.find(Requester.class, id));
    }

    @Override
    public List<Requester> findAllOrdered() {
        return em.createQuery(
            "SELECT r FROM Requester r ORDER BY r.displayName ASC",
            Requester.class
        ).getResultList();
    }
}