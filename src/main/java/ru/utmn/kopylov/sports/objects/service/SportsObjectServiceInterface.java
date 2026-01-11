package ru.utmn.kopylov.sports.objects.service;

import ru.utmn.kopylov.sports.objects.model.SportsObject;

public interface SportsObjectServiceInterface {

    Iterable<SportsObject> getAll();

    SportsObject getOne(Integer id);

    SportsObject add(SportsObject obj);

    void update(SportsObject obj);

    void delete(Integer id);
}
