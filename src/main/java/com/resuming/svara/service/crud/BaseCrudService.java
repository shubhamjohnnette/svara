package com.resuming.svara.service.crud;

import com.resuming.svara.exception.BadRequestException;
import com.resuming.svara.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public abstract class BaseCrudService<T, ID, R extends JpaRepository<T, ID>> implements CrudService<T, ID> {

    protected final R repository;

    public BaseCrudService(R repository) {
        this.repository = repository;
    }

    @Override
    public T create(T entity) {
        if (entity == null) {
            throw new BadRequestException("Entity cannot be null");
        }
        return repository.save(entity);
    }

    @Override
    public T findById(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource with ID '" + id + "' not found"));
    }

    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    public T update(ID id, T entity) {
        if (id == null || !repository.existsById(id)) {
            throw new ResourceNotFoundException("Resource with ID '" + id + "' not found for update");
        }
        return repository.save(entity);
    }

    @Override
    public void deleteById(ID id) {
        if (id == null || !repository.existsById(id)) {
            throw new ResourceNotFoundException("Resource with ID '" + id + "' not found for deletion");
        }
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(ID id) {
        if (id == null) {
            return false;
        }
        return repository.existsById(id);
    }
}
