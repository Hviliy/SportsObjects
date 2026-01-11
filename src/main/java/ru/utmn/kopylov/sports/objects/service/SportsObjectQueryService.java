package ru.utmn.kopylov.sports.objects.service;

import ru.utmn.kopylov.sports.objects.dto.DateStats;
import ru.utmn.kopylov.sports.objects.dto.RegionCount;
import ru.utmn.kopylov.sports.objects.model.SportsObject;

import java.time.LocalDate;
import java.util.List;

public interface SportsObjectQueryService {

    List<RegionCount> topRegions(int limit);

    List<SportsObject> search(String q, int limit);

    List<SportsObject> byRegistryDateBetween(LocalDate from, LocalDate to, int limit);

    DateStats registryDateStats();

    List<SportsObject> randomSample(int limit);
}
