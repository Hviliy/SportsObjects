package ru.utmn.kopylov.sports.objects.service;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectCsvRepository;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectJdbcRepository;

import java.util.Collection;
import java.util.stream.StreamSupport;

@Service
@Profile("JdbcEngine")
public class SportsObjectJdbcService implements SportsObjectServiceInterface {

    private final SportsObjectJdbcRepository repository;

    public SportsObjectJdbcService(SportsObjectJdbcRepository repository, SportsObjectCsvRepository csvRepository) {
        this.repository = repository;

        if (repository.count() == 0 && csvRepository.count() > 0) {
            Iterable<SportsObject> all = csvRepository.findAll();
            Collection<SportsObject> collection = StreamSupport.stream(all.spliterator(), false).toList();
            repository.save(collection);
        }
    }

    @Override
    public Iterable<SportsObject> getAll() {
        return repository.findAll();
    }

    @Override
    public SportsObject getOne(Integer id) {
        if (!repository.exists(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не существует");
        }
        return repository.findById(id);
    }

    @Override
    public SportsObject add(SportsObject obj) {
        if (obj.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Поле id обязательно");
        }
        if (repository.exists(obj.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Запись создана ранее");
        }
        return repository.save(obj);
    }

    @Override
    public void update(SportsObject obj) {
        if (obj.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Поле id обязательно");
        }
        if (!repository.exists(obj.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не существует");
        }
        repository.save(obj);
    }

    @Override
    public void delete(Integer id) {
        if (!repository.exists(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не существует");
        }
        repository.deleteById(id);
    }
}