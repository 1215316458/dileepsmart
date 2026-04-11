package com.ecommerce.dileepsmart.repositories;

import java.util.List;
import java.util.Optional;

import com.ecommerce.dileepsmart.models.BaseEntity;

public interface Repository<T extends BaseEntity<ID>,ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void deleteById(ID id);
    boolean existsById(ID id);
    long count();
}
