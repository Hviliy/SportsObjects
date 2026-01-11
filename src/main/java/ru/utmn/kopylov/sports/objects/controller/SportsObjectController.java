package ru.utmn.kopylov.sports.objects.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.service.SportsObjectServiceInterface;

@RestController
@RequestMapping("/api/objects")
public class SportsObjectController {

    private final SportsObjectServiceInterface service;

    public SportsObjectController(SportsObjectServiceInterface service) {
        this.service = service;
    }

    @Operation(summary = "Возвращает все объекты спорта")
    @GetMapping
    public Iterable<SportsObject> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Возвращает объект по id")
    @GetMapping("/{id}")
    public SportsObject getOne(@PathVariable Integer id) {
        return service.getOne(id);
    }

    @Operation(summary = "Создает новый объект")
    @PostMapping
    public ResponseEntity<SportsObject> add(@RequestBody SportsObject sportsObject) {
        SportsObject created = service.add(sportsObject);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Operation(summary = "Обновляет существующий объект")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping
    public void update(@RequestBody SportsObject sportsObject) {
        service.update(sportsObject);
    }

    @Operation(summary = "Удаляет объект по id")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}