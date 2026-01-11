package ru.utmn.kopylov.sports.objects.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ru.utmn.kopylov.sports.objects.model.SportsObject;

@Repository
public interface SportsObjectJpaRepository extends CrudRepository<SportsObject, Integer> {
}
