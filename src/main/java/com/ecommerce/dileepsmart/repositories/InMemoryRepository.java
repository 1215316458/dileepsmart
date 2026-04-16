package com.ecommerce.dileepsmart.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.ecommerce.dileepsmart.models.BaseEntity;

public abstract class InMemoryRepository<T extends BaseEntity<ID>, ID> implements Repository<T, ID>{
    protected Map<ID, T> store = new ConcurrentHashMap<>();
    
    @Override
    public T save(T entity) {
        store.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public boolean existsById(ID id) {
        return store.containsKey(id);
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(ID id) {
        store.remove(id);
    }

    @Override
    public long count() {
        return store.size();
    }
}
