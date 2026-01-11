package ru.utmn.kopylov.sports.objects.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;
import ru.utmn.kopylov.sports.objects.model.SportsObject;
import ru.utmn.kopylov.sports.objects.service.SportsObjectService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Repository
@Profile({"CsvEngine", "JdbcEngine", "JpaEngine"})
public class SportsObjectCsvRepository implements CommonRepository<SportsObject, Integer> {

    private final Map<Integer, SportsObject> objects = new HashMap<>();

    @PostConstruct
    private void readAllLines() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        try (
                InputStream is = SportsObjectService.class.getResourceAsStream("/Объекты спорта.csv")
        ) {
            if (is == null) {
                throw new IllegalStateException("Файл csv не найден");
            }

            try (
                    InputStreamReader streamReader = new InputStreamReader(is, Charset.forName("windows-1251"));
                    BufferedReader reader = new BufferedReader(streamReader)
            ) {
                reader.readLine();

                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    String[] fields = parseLine(line);
                    if (fields == null || fields.length != 5) {
                        continue;
                    }

                    String idRaw = fields[0];
                    if (idRaw == null || idRaw.isBlank()) continue;

                    SportsObject obj = new SportsObject();
                    obj.setId(Integer.parseInt(idRaw.trim()));
                    obj.setName(cleanField(fields[1]));
                    obj.setRegion(cleanField(fields[2]));
                    obj.setFullAddress(cleanField(fields[3]));

                    String dateRaw = fields[4];
                    obj.setRegistryDate(dateRaw != null && !dateRaw.isBlank()
                            ? LocalDate.parse(dateRaw.trim(), formatter)
                            : null);

                    objects.put(obj.getId(), obj);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения csv файла.", e);
        }
    }

    private String[] parseLine(String line) {
        int firstComma = line.indexOf(',');
        if (firstComma < 0) return null;

        String id = line.substring(0, firstComma);

        String rest = line.substring(firstComma + 1);
        if (rest.startsWith("\"")) rest = rest.substring(1);
        if (rest.endsWith("\"")) rest = rest.substring(0, rest.length() - 1);

        String[] parts = rest.split("\",\"", -1);
        if (parts.length != 4) {
            return null;
        }

        return new String[]{id, parts[0], parts[1], parts[2], parts[3]};
    }

    private String cleanField(String s) {
        if (s == null) return null;
        s = s.trim();

        s = s.replace("\"\"", "\"");

        long quotes = s.chars().filter(ch -> ch == '"').count();
        if (quotes % 2 == 1) {
            if (s.startsWith("\"")) s = s.substring(1);
            else if (s.endsWith("\"")) s = s.substring(0, s.length() - 1);
        }

        return s;
    }

    @Override
    public SportsObject save(SportsObject domain) {
        objects.put(domain.getId(), domain);
        return objects.get(domain.getId());
    }

    @Override
    public Iterable<SportsObject> save(Collection<SportsObject> domains) {
        domains.forEach(this::save);
        return findAll();
    }

    @Override
    public void deleteById(Integer id) {
        objects.remove(id);
    }

    @Override
    public void delete(SportsObject domain) {
        deleteById(domain.getId());
    }

    @Override
    public SportsObject findById(Integer id) {
        return objects.get(id);
    }

    @Override
    public Iterable<SportsObject> findAll() {
        return objects.values();
    }

    @Override
    public boolean exists(Integer id) {
        return objects.containsKey(id);
    }

    @Override
    public long count() {
        return objects.size();
    }
}