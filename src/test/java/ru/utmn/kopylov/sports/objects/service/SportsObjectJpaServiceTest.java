package ru.utmn.kopylov.sports.objects.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectJpaRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SportsObjectJpaServiceTest {

    @Mock
    private SportsObjectJpaRepository repository;

    @InjectMocks
    private SportsObjectJpaService service;

    SportsObject o1, o2;

    @BeforeEach
    void setUp() {
        o1 = new SportsObject();
        o1.setId(1);
        o1.setName("Test");

        o2 = new SportsObject();
        o2.setId(2);
        o2.setName("Another");
    }

    @Test
    void getAllTest() {
        when(repository.findAll()).thenReturn(List.of(o1, o2));

        List<SportsObject> result = (List<SportsObject>) service.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Test", result.get(0).getName());

        verify(repository, times(1)).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void deleteTest() {
        when(repository.existsById(1)).thenReturn(true);
        doNothing().when(repository).deleteById(1);

        service.delete(1);

        verify(repository, times(1)).existsById(1);
        verify(repository, times(1)).deleteById(1);
        verify(repository, never()).findById(1);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void updateNotFoundTest() {
        when(repository.existsById(999)).thenReturn(false);

        var o = new SportsObject();
        o.setId(999);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.update(o)
        );

        assertEquals(404, ex.getStatusCode().value());
        assertEquals("Запись не существует", ex.getReason());

        verify(repository, times(1)).existsById(999);
        verifyNoMoreInteractions(repository);
    }
}
