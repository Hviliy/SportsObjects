package ru.utmn.kopylov.sports.objects.repository;

import java.util.Collection;

public interface CommonRepository<T, ID> {

    T save(T domain);

    Iterable<T> save(Collection<T> domains);

    void deleteById(ID id);

    void delete(T domain);

    T findById(ID id);

    Iterable<T> findAll();

    boolean exists(ID id);

    long count();
}
