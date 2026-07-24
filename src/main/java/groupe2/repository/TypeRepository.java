package groupe2.repository;


import groupe2.entity.Type;

import java.util.List;

public interface TypeRepository {

    Type save(Type type);

    List<Type> findAll();

    Type findById(Long id);

    Type findByIdWithProducts(Long id);

    void delete(Long id);

    long countProducts(Long typeId);
}
