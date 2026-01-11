package ru.utmn.kopylov.sports.objects.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.utmn.kopylov.sports.objects.dto.DateStats;
import ru.utmn.kopylov.sports.objects.dto.RegionCount;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.service.SportsObjectQueryService;

import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/objects/query")
public class SportsObjectQueryController {

    private final SportsObjectQueryService queryService;

    public SportsObjectQueryController(SportsObjectQueryService queryService) {
        this.queryService = queryService;
    }

    @Operation(summary = "Топ регионов по количеству объектов")
    @GetMapping("/top-regions")
    public List<RegionCount> topRegions(@RequestParam(defaultValue = "10") int limit) {
        return queryService.topRegions(limit);
    }

    @Operation(summary = "Поиск по подстроке в названии или адресе")
    @GetMapping("/search")
    public List<SportsObject> search(@RequestParam String q,
                                     @RequestParam(defaultValue = "50") int limit) {
        return queryService.search(q, limit);
    }

    @Operation(summary = "Объекты с датой внесения в реестр в диапазоне",
            description = "Форматы дат: yyyy-MM-dd или dd.MM.yyyy или просто yyyy (год).")
    @GetMapping("/date-between")
    public List<SportsObject> byDateBetween(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(defaultValue = "50") int limit
    ) {
        LocalDate fromDate = parseFlexibleDate(from, true);
        LocalDate toDate = parseFlexibleDate(to, false);

        if (toDate.isBefore(fromDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Параметр 'to' не может быть меньше 'from'");
        }

        return queryService.byRegistryDateBetween(fromDate, toDate, limit);
    }

    private LocalDate parseFlexibleDate(String raw, boolean isFrom) {
        if (raw == null || raw.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Параметр даты не должен быть пустым");
        }

        String s = raw.trim();

        if (s.matches("^\\d{4}$")) {
            int y = Integer.parseInt(s);
            return isFrom ? Year.of(y).atDay(1) : Year.of(y).atMonth(12).atEndOfMonth();
        }

        try {
            return LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException ignored) {}

        try {
            return LocalDate.parse(s, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        } catch (DateTimeParseException ignored) {}

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Неверный формат даты: '" + raw + "'.yyyy-MM-dd или dd.MM.yyyy или yyyy"
        );
    }

    @Operation(summary = "Статистика по датам внесения в реестр")
    @GetMapping("/date-stats")
    public DateStats dateStats() {
        return queryService.registryDateStats();
    }

    @Operation(summary = "Случайная выборка объектов")
    @GetMapping("/random")
    public List<SportsObject> random(@RequestParam(defaultValue = "10") int limit) {
        return queryService.randomSample(limit);
    }
}
