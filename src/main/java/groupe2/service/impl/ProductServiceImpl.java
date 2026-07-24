package groupe2.service.impl;



import groupe2.entity.Product;
import groupe2.entity.Type;
import groupe2.repository.ProductRepository;
import groupe2.repository.TypeRepository;
import groupe2.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository repository ;

    @Autowired
    private TypeRepository typeRepository;

    @Override
    @Transactional
    public Product save(Product product) {
        Long typeId = (product.getType() != null) ? product.getType().getId() : null;
        return save(product, typeId);
    }

    /**
     * Rattache le produit a un Type gere par l'EntityManager avant l'enregistrement.
     * Sans ca, un Type venant du formulaire ou du JSON serait detache et provoquerait une erreur Hibernate.
     */
    @Override
    @Transactional
    public Product save(Product product, Long typeId) {
        Type type = (typeId != null) ? typeRepository.findById(typeId) : null;
        product.setType(type);

        if (product.getId() != null) {
            Product existing = repository.findById(product.getId());

            if (existing != null) {
                existing.setLibelle(product.getLibelle());
                existing.setPrix(product.getPrix());
                existing.setType(type);
                return repository.save(existing);
            }
        }
        return repository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByTypeId(Long typeId) {
        return repository.findByTypeId(typeId);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(id);
    }
}
