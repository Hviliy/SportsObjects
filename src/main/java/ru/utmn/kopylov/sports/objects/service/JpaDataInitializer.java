package ru.utmn.kopylov.sports.objects.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectCsvRepository;
import ru.utmn.kopylov.sports.objects.repository.SportsObjectJpaRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("JpaEngine")
public class JpaDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(JpaDataInitializer.class);

    private final SportsObjectJpaRepository jpaRepository;
    private final SportsObjectCsvRepository csvRepository;

    public JpaDataInitializer(SportsObjectJpaRepository jpaRepository, SportsObjectCsvRepository csvRepository) {
        this.jpaRepository = jpaRepository;
        this.csvRepository = csvRepository;
    }

    @PostConstruct
    @Transactional
    public void init() {
        long existing = jpaRepository.count();
        if (existing > 0) {
            log.info("таблица уже заполнена ({} записей). Загрузка из CSV не требуется.", existing);
            return;
        }

        long csvCount = csvRepository.count();
        if (csvCount == 0) {
            log.warn("CSV-репозиторий пуст. Нечего загружать в БД.");
            return;
        }

        log.info("таблица пустая. Загружаем данные из CSV ({} записей)...", csvCount);

        final int batchSize = 500;

        List<SportsObject> batch = new ArrayList<>(batchSize);
        long saved = 0;
        long skipped = 0;

        for (SportsObject obj : csvRepository.findAll()) {
            if (obj == null || obj.getId() == null) {
                skipped++;
                continue;
            }

            batch.add(obj);

            if (batch.size() >= batchSize) {
                saved += flushBatch(batch);
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            saved += flushBatch(batch);
        }

        log.info("загрузка завершена. Сохранено: {}, пропущено: {}. Итого в БД: {}",
                saved, skipped, jpaRepository.count());
    }

    private long flushBatch(List<SportsObject> batch) {
        try {
            jpaRepository.saveAll(batch);
            return batch.size();
        } catch (Exception e) {
            log.warn("Ошибка пакетной вставки ({} записей). Пробую вставлять по одной.", batch.size(), e);
            long saved = 0;
            for (SportsObject obj : batch) {
                try {
                    jpaRepository.save(obj);
                    saved++;
                } catch (Exception ex) {
                    log.warn("Не удалось сохранить запись id={}. Запись пропущена.", obj.getId(), ex);
                }
            }
            return saved;
        }
    }
}
