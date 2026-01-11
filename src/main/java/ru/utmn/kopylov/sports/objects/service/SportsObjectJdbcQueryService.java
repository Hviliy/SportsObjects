package ru.utmn.kopylov.sports.objects.service;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import ru.utmn.kopylov.sports.objects.dto.DateStats;
import ru.utmn.kopylov.sports.objects.dto.RegionCount;
import ru.utmn.kopylov.sports.objects.model.SportsObject;

import java.sql.ResultSet;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Profile("JdbcEngine")
public class SportsObjectJdbcQueryService implements SportsObjectQueryService {

    private final NamedParameterJdbcTemplate template;

    public SportsObjectJdbcQueryService(NamedParameterJdbcTemplate template) {
        this.template = template;
    }

    private final RowMapper<SportsObject> rowMapper = (ResultSet rs, int rowNum) -> {
        SportsObject obj = new SportsObject();
        obj.setId(rs.getInt("id"));
        obj.setName(rs.getString("name"));
        obj.setRegion(rs.getString("region"));
        obj.setFullAddress(rs.getString("full_address"));
        Date d = rs.getDate("registry_date");
        obj.setRegistryDate(d != null ? d.toLocalDate() : null);
        return obj;
    };

    @Override
    public List<RegionCount> topRegions(int limit) {
        String sql = """
            select coalesce(region, 'Не указан') as region, count(*) as cnt
            from sports_object
            group by coalesce(region, 'Не указан')
            order by cnt desc
            limit :limit
        """;
        Map<String, Object> p = Map.of("limit", clamp(limit, 1, 100));
        return template.query(sql, p, (rs, i) ->
                new RegionCount(rs.getString("region"), rs.getLong("cnt")));
    }

    @Override
    public List<SportsObject> search(String q, int limit) {
        String sql = """
            select id, name, region, full_address, registry_date
            from sports_object
            where lower(coalesce(name,'')) like :q
               or lower(coalesce(full_address,'')) like :q
            order by id
            limit :limit
        """;
        Map<String, Object> p = new HashMap<>();
        p.put("q", "%" + safeLike(q) + "%");
        p.put("limit", clamp(limit, 1, 200));
        return template.query(sql, p, rowMapper);
    }

    @Override
    public List<SportsObject> byRegistryDateBetween(LocalDate from, LocalDate to, int limit) {
        String sql = """
            select id, name, region, full_address, registry_date
            from sports_object
            where registry_date between :from and :to
            order by registry_date, id
            limit :limit
        """;
        Map<String, Object> p = new HashMap<>();
        p.put("from", from);
        p.put("to", to);
        p.put("limit", clamp(limit, 1, 200));
        return template.query(sql, p, rowMapper);
    }

    @Override
    public DateStats registryDateStats() {
        String sql = """
            select
              min(registry_date) as min_d,
              max(registry_date) as max_d,
              sum(case when registry_date is null then 1 else 0 end) as null_cnt
            from sports_object
        """;
        return template.queryForObject(sql, Map.of(), (rs, i) -> {
            Date min = rs.getDate("min_d");
            Date max = rs.getDate("max_d");
            long nulls = rs.getLong("null_cnt");
            return new DateStats(min != null ? min.toLocalDate() : null,
                    max != null ? max.toLocalDate() : null,
                    nulls);
        });
    }

    @Override
    public List<SportsObject> randomSample(int limit) {
        String sql = """
            select id, name, region, full_address, registry_date
            from sports_object
            order by rand()
            limit :limit
        """;
        Map<String, Object> p = Map.of("limit", clamp(limit, 1, 200));
        return template.query(sql, p, rowMapper);
    }

    private static int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    private static String safeLike(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase();
    }
}
