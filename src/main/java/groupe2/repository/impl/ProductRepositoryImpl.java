package groupe2.repository.impl;

import groupe2.entity.Product;
import groupe2.repository.ProductRepository;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.List;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public Product save(Product product) {
        if (product.getId() == null) {
            entityManager.persist(product);
            return product;
        }
        return entityManager.merge(product);
    }

    @Override
    public List<Product> findAll() {
        return entityManager
                .createQuery("SELECT p FROM Product p LEFT JOIN FETCH p.type ORDER BY p.id", Product.class)
                .getResultList();
    }

    @Override
    public Product findById(Long id) {
        return entityManager.find(Product.class, id);
    }

    @Override
    public List<Product> findByTypeId(Long typeId) {
        return entityManager
                .createQuery("SELECT p FROM Product p WHERE p.type.id = :typeId ORDER BY p.id", Product.class)
                .setParameter("typeId", typeId)
                .getResultList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = findById(id);

        if(product != null) {
            entityManager.remove(product);
        }
    }
}
