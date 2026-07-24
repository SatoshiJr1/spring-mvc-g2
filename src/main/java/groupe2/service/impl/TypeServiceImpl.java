package groupe2.service.impl;


import groupe2.entity.Type;
import groupe2.repository.TypeRepository;
import groupe2.service.TypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TypeServiceImpl implements TypeService {

    @Autowired
    private TypeRepository repository;

    @Override
    @Transactional
    public Type save(Type type) {
        if (type.getId() != null) {
            Type existing = repository.findById(type.getId());

            if (existing != null) {
                existing.setLibelle(type.getLibelle());
                existing.setDescription(type.getDescription());
                return repository.save(existing);
            }
        }
        return repository.save(type);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Type> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Type findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Type findByIdWithProducts(Long id) {
        return repository.findByIdWithProducts(id);
    }

    /** Supprime le Type ainsi que ses produits (cascade + orphanRemoval sur la relation OneToMany). */
    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countProducts(Long typeId) {
        return repository.countProducts(typeId);
    }
}
