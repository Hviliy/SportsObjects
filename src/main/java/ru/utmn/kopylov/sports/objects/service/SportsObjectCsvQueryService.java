package ru.utmn.kopylov.sports.objects.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import ru.utmn.kopylov.sports.objects.dto.DateStats;
import ru.utmn.kopylov.sports.objects.dto.RegionCount;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectCsvRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@Profile("CsvEngine")
public class SportsObjectCsvQueryService implements SportsObjectQueryService {

    private final SportsObjectCsvRepository repository;

    public SportsObjectCsvQueryService(SportsObjectCsvRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<RegionCount> topRegions(int limit) {
        int lim = clamp(limit, 1, 100);

        Map<String, Long> counts = StreamSupport.stream(repository.findAll().spliterator(), false)
                .map(o -> o.getRegion() == null || o.getRegion().isBlank() ? "Не указан" : o.getRegion().trim())
                .collect(Collectors.groupingBy(r -> r, Collectors.counting()));

        return counts.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(lim)
                .map(e -> new RegionCount(e.getKey(), e.getValue()))
                .toList();
    }

    @Override
    public List<SportsObject> search(String q, int limit) {
        int lim = clamp(limit, 1, 200);
        String needle = (q == null ? "" : q.trim().toLowerCase());

        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .filter(o -> containsIgnoreCase(o.getName(), needle) || containsIgnoreCase(o.getFullAddress(), needle))
                .sorted(Comparator.comparing(SportsObject::getId))
                .limit(lim)
                .toList();
    }

    @Override
    public List<SportsObject> byRegistryDateBetween(LocalDate from, LocalDate to, int limit) {
        int lim = clamp(limit, 1, 200);

        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .filter(o -> o.getRegistryDate() != null)
                .filter(o -> !o.getRegistryDate().isBefore(from) && !o.getRegistryDate().isAfter(to))
                .sorted(Comparator.comparing(SportsObject::getRegistryDate).thenComparing(SportsObject::getId))
                .limit(lim)
                .toList();
    }

    @Override
    public DateStats registryDateStats() {
        LocalDate min = null;
        LocalDate max = null;
        long nulls = 0;

        for (SportsObject o : repository.findAll()) {
            LocalDate d = o.getRegistryDate();
            if (d == null) {
                nulls++;
                continue;
            }
            if (min == null || d.isBefore(min)) min = d;
            if (max == null || d.isAfter(max)) max = d;
        }

        return new DateStats(min, max, nulls);
    }

    @Override
    public List<SportsObject> randomSample(int limit) {
        int lim = clamp(limit, 1, 200);

        List<SportsObject> all = StreamSupport.stream(repository.findAll().spliterator(), false)
                .collect(Collectors.toList());

        Collections.shuffle(all);
        if (all.size() <= lim) return all;
        return all.subList(0, lim);
    }

    private static boolean containsIgnoreCase(String haystack, String needleLower) {
        if (needleLower == null || needleLower.isEmpty()) return true;
        if (haystack == null) return false;
        return haystack.toLowerCase().contains(needleLower);
    }

    private static int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }
}
