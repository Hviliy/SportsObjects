package ru.utmn.kopylov.sports.objects.repository;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;
import ru.utmn.kopylov.sports.objects.model.SportsObject;

import java.sql.ResultSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Repository
@Profile("JdbcEngine")
public class SportsObjectJdbcRepository implements CommonRepository<SportsObject, Integer> {

    private static final String SQL_INSERT = """
            insert into sports_object
                (id, name, region, full_address, registry_date)
            values
                (:id, :name, :region, :fullAddress, :registryDate)
            """;

    private static final String SQL_UPDATE = """
            update sports_object
                set name = :name,
                    region = :region,
                    full_address = :fullAddress,
                    registry_date = :registryDate
            where id = :id
            """;

    private static final String SQL_DELETE = "delete from sports_object where id = :id";

    private static final String SQL_EXIST = "select count(*) > 0 from sports_object where id = :id";

    private static final String SQL_FIND_ALL = "select id, name, region, full_address, registry_date from sports_object";

    private static final String SQL_FIND_BY_ID = SQL_FIND_ALL + " where id = :id";

    private static final String SQL_COUNT = "select count(*) from sports_object";

    private final NamedParameterJdbcTemplate template;

    public SportsObjectJdbcRepository(NamedParameterJdbcTemplate template) {
        this.template = template;
    }

    @Override
    public SportsObject save(SportsObject domain) {
        if (exists(domain.getId())) {
            return insertOrUpdate(SQL_UPDATE, domain);
        }
        return insertOrUpdate(SQL_INSERT, domain);
    }

    private SportsObject insertOrUpdate(final String sql, SportsObject domain) {
        Map<String, Object> namedParameter = new HashMap<>();
        namedParameter.put("id", domain.getId());
        namedParameter.put("name", domain.getName());
        namedParameter.put("region", domain.getRegion());
        namedParameter.put("fullAddress", domain.getFullAddress());
        namedParameter.put("registryDate", domain.getRegistryDate());

        template.update(sql, namedParameter);
        return findById(domain.getId());
    }

    @Override
    public Iterable<SportsObject> save(Collection<SportsObject> domains) {
        template.batchUpdate(SQL_INSERT, SqlParameterSourceUtils.createBatch(domains));
        return findAll();
    }

    @Override
    public void deleteById(Integer id) {
        Map<String, Integer> namedParameter = Collections.singletonMap("id", id);
        template.update(SQL_DELETE, namedParameter);
    }

    @Override
    public void delete(SportsObject domain) {
        deleteById(domain.getId());
    }

    @Override
    public SportsObject findById(Integer id) {
        Map<String, Integer> namedParameter = Collections.singletonMap("id", id);
        return template.queryForObject(SQL_FIND_BY_ID, namedParameter, sportsObjectRowMapper);
    }

    @Override
    public Iterable<SportsObject> findAll() {
        return template.query(SQL_FIND_ALL, sportsObjectRowMapper);
    }

    private final RowMapper<SportsObject> sportsObjectRowMapper = (ResultSet rs, int rowNum) -> {
        SportsObject obj = new SportsObject();
        obj.setId(rs.getInt("id"));
        obj.setName(rs.getString("name"));
        obj.setRegion(rs.getString("region"));
        obj.setFullAddress(rs.getString("full_address"));

        var date = rs.getDate("registry_date");
        obj.setRegistryDate(date != null ? date.toLocalDate() : null);

        return obj;
    };

    @Override
    public boolean exists(Integer id) {
        Map<String, Integer> namedParameter = Collections.singletonMap("id", id);
        Boolean value = template.queryForObject(SQL_EXIST, namedParameter, Boolean.class);
        return Boolean.TRUE.equals(value);
    }

    @Override
    public long count() {
        Long value = template.queryForObject(SQL_COUNT, Collections.emptyMap(), Long.class);
        return value != null ? value : 0L;
    }
}
