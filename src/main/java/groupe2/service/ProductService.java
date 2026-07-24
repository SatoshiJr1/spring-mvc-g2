package groupe2.service;


import groupe2.entity.Product;

import java.util.List;

public interface ProductService {

    Product save(Product product);

    Product save(Product product, Long typeId);

    List<Product> findAll();

    Product findById(Long id);

    List<Product> findByTypeId(Long typeId);

    void delete(Long id);
}
