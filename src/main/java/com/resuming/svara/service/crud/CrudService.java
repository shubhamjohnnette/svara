package com.resuming.svara.service.crud;

import java.util.List;

public interface CrudService<T, ID> {
    T create(T entity);
    T findById(ID id);
    List<T> findAll();
    T update(ID id, T entity);
    void deleteById(ID id);
    boolean existsById(ID id);
}
