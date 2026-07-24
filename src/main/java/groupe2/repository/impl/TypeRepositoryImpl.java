package groupe2.repository.impl;

import groupe2.entity.Type;
import groupe2.repository.TypeRepository;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.List;

@Repository
public class TypeRepositoryImpl implements TypeRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public Type save(Type type) {
        if (type.getId() == null) {
            entityManager.persist(type);
            return type;
        }
        return entityManager.merge(type);
    }

    @Override
    public List<Type> findAll() {
        return entityManager
                .createQuery("FROM Type t ORDER BY t.libelle", Type.class)
                .getResultList();
    }

    @Override
    public Type findById(Long id) {
        return entityManager.find(Type.class, id);
    }

    /** Charge le Type et sa collection de Products en une seule requete (evite LazyInitializationException). */
    @Override
    public Type findByIdWithProducts(Long id) {
        try {
            return entityManager
                    .createQuery("SELECT DISTINCT t FROM Type t LEFT JOIN FETCH t.products WHERE t.id = :id", Type.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Type type = findById(id);

        if (type != null) {
            entityManager.remove(type);
        }
    }

    @Override
    public long countProducts(Long typeId) {
        return entityManager
                .createQuery("SELECT COUNT(p) FROM Product p WHERE p.type.id = :id", Long.class)
                .setParameter("id", typeId)
                .getSingleResult();
    }
}
