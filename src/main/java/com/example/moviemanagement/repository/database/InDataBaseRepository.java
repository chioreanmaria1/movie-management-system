package com.example.moviemanagement.repository.database;

import com.example.moviemanagement.repository.BaseRepository;
import com.example.moviemanagement.repository.HasId;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional
public class InDataBaseRepository<T extends HasId> implements BaseRepository<T> {
    private final Class<T> entityClass;
    private final EntityManager entityManager;

    public InDataBaseRepository(Class<T> entityClass, EntityManager entityManager) {
        this.entityClass = entityClass;
        this.entityManager = entityManager;
    }

    @Override
    public void save(T object) {
        if (object.getId() == null || object.getId().isEmpty()) {
            object.setId(UUID.randomUUID().toString());
        }
        entityManager.merge(object);
    }

    @Override
    public void update(T item){
        entityManager.merge(item);
    }

    @Override
    public List<T> findAll() {
        String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
        return entityManager.createQuery(jpql, entityClass).getResultList();
    }

    @Override
    public T findById(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        return entityManager.find(entityClass, id);
    }

    @Override
    public void delete(String id) {
        T found = findById(id);
        if (found != null) {
            entityManager.remove(found);
        }
    }
}