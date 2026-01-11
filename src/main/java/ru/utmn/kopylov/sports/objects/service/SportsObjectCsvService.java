package ru.utmn.kopylov.sports.objects.service;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectCsvRepository;

@Service
@Profile("CsvEngine")
public class SportsObjectCsvService implements SportsObjectServiceInterface {

    private final SportsObjectCsvRepository repository;

    public SportsObjectCsvService(SportsObjectCsvRepository repository) {
        this.repository = repository;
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
