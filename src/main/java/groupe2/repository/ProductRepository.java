package groupe2.repository;



import groupe2.entity.Product;

import java.util.List;

public interface ProductRepository {

    Product save(Product product);

    List<Product> findAll();

    Product findById(Long id);

    List<Product> findByTypeId(Long typeId);

    void delete(Long id);
}
