package ru.utmn.kopylov.sports.objects.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.utmn.kopylov.sports.objects.dto.RegionCount;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectCsvRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("CsvEngine")
class SportsObjectQueryServiceTest {

    @Autowired
    private SportsObjectQueryService service;

    @MockitoBean
    private SportsObjectCsvRepository csvRepository;

    @Test
    void topRegionsTest() {
        SportsObject a = new SportsObject();
        a.setId(1);
        a.setRegion("Регион A");

        SportsObject b = new SportsObject();
        b.setId(2);
        b.setRegion("Регион A");

        SportsObject c = new SportsObject();
        c.setId(3);
        c.setRegion("Регион B");

        when(csvRepository.findAll()).thenReturn(List.of(a, b, c));
        when(csvRepository.count()).thenReturn(3L);

        List<RegionCount> result = service.topRegions(10);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("Регион A", result.get(0).getRegion());
        assertEquals(2L, result.get(0).getCount());
    }
}