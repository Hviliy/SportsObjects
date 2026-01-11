package ru.utmn.kopylov.sports.objects.service;

import org.springframework.http.HttpStatus;
// import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectCsvRepository;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectJdbcRepository;

import java.util.Collection;
import java.util.stream.StreamSupport;

// @Service
public class SportsObjectService {

    private final SportsObjectCsvRepository csvRepository;
    private final SportsObjectJdbcRepository jdbcRepository;

    public SportsObjectService(SportsObjectCsvRepository csvRepository, SportsObjectJdbcRepository jdbcRepository) {
        this.csvRepository = csvRepository;
        this.jdbcRepository = jdbcRepository;

        if (jdbcRepository.count() == 0 && csvRepository.count() > 0) {
            Iterable<SportsObject> all = csvRepository.findAll();
            Collection<SportsObject> collection = StreamSupport.stream(all.spliterator(), false).toList();
            jdbcRepository.save(collection);
        }
    }

    public Iterable<SportsObject> getAll() {
        return jdbcRepository.findAll();
    }

    public SportsObject getOne(Integer id) {
        if (!jdbcRepository.exists(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не существует");
        }
        return jdbcRepository.findById(id);
    }

    public SportsObject add(SportsObject obj) {
        if (obj.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Поле id обязательно");
        }
        if (jdbcRepository.exists(obj.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Запись создана ранее");
        }
        return jdbcRepository.save(obj);
    }

    public void update(SportsObject obj) {
        if (obj.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Поле id обязательно");
        }
        if (!jdbcRepository.exists(obj.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не существует");
        }
        jdbcRepository.save(obj);
    }

    public void delete(Integer id) {
        if (!jdbcRepository.exists(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не существует");
        }
        jdbcRepository.deleteById(id);
    }
}