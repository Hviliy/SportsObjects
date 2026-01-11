package ru.utmn.kopylov.sports.objects.controller;

import org.hamcrest.core.Is;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectJpaRepository;
import ru.utmn.kopylov.sports.objects.service.SportsObjectJpaService;

import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = SportsObjectController.class,
        excludeAutoConfiguration = SecurityAutoConfiguration.class
)
@Import(SportsObjectJpaService.class)
@ActiveProfiles("JpaEngine")
public class SportsObjectControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    SportsObjectJpaRepository repository;

    @Test
    void addTest() throws Exception {
        given(repository.existsById(999)).willReturn(false);

        SportsObject saved = new SportsObject();
        saved.setId(999);
        saved.setName("Тестовый объект");
        saved.setRegion("Регион A");
        saved.setFullAddress("Адрес");

        given(repository.save(org.mockito.ArgumentMatchers.any(SportsObject.class))).willReturn(saved);

        mvc.perform(
                        post("/api/objects")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "id": 999,
                                          "name": "Тестовый объект",
                                          "region": "Регион A",
                                          "fullAddress": "Адрес"
                                        }
                                        """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", Is.is(999)))
                .andExpect(jsonPath("$.name", Is.is("Тестовый объект")));
    }

    @Test
    void getOneTest() throws Exception {
        SportsObject o1 = new SportsObject();
        o1.setId(1);
        o1.setName("Манеж");
        o1.setRegion("Регион B");

        // Важно: в сервисе сначала existsById, потом findById
        given(repository.existsById(1)).willReturn(true);
        given(repository.findById(1)).willReturn(Optional.of(o1));

        mvc.perform(
                        get("/api/objects/1")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", Is.is("Манеж")))
                .andExpect(jsonPath("$.region", Is.is("Регион B")));
    }
}
