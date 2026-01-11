package ru.utmn.kopylov.sports.objects.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import ru.utmn.kopylov.sports.objects.dto.DateStats;
import ru.utmn.kopylov.sports.objects.dto.RegionCount;
import ru.utmn.kopylov.sports.objects.model.SportsObject;

import java.time.LocalDate;
import java.util.List;

@Service
@Profile("JpaEngine")
public class SportsObjectJpaQueryService implements SportsObjectQueryService {

    private final EntityManager em;

    public SportsObjectJpaQueryService(EntityManager em) {
        this.em = em;
    }

    @Override
    public List<RegionCount> topRegions(int limit) {
        var q = em.createQuery("""
                select new ru.utmn.kopylov.sports.objects.dto.RegionCount(
                    coalesce(o.region, 'Не указан'),
                    count(o)
                )
                from SportsObject o
                group by coalesce(o.region, 'Не указан')
                order by count(o) desc
                """, RegionCount.class);
        q.setMaxResults(clamp(limit, 1, 100));
        return q.getResultList();
    }

    @Override
    public List<SportsObject> search(String query, int limit) {
        String qStr = "%" + (query == null ? "" : query.trim().toLowerCase()) + "%";
        TypedQuery<SportsObject> q = em.createQuery("""
                select o from SportsObject o
                where lower(coalesce(o.name, '')) like :q
                   or lower(coalesce(o.fullAddress, '')) like :q
                order by o.id
                """, SportsObject.class);
        q.setParameter("q", qStr);
        q.setMaxResults(clamp(limit, 1, 200));
        return q.getResultList();
    }

    @Override
    public List<SportsObject> byRegistryDateBetween(LocalDate from, LocalDate to, int limit) {
        TypedQuery<SportsObject> q = em.createQuery("""
                select o from SportsObject o
                where o.registryDate between :from and :to
                order by o.registryDate, o.id
                """, SportsObject.class);
        q.setParameter("from", from);
        q.setParameter("to", to);
        q.setMaxResults(clamp(limit, 1, 200));
        return q.getResultList();
    }

    @Override
    public DateStats registryDateStats() {
        Object[] row = em.createQuery("""
                select min(o.registryDate), max(o.registryDate),
                       sum(case when o.registryDate is null then 1 else 0 end)
                from SportsObject o
                """, Object[].class).getSingleResult();

        LocalDate min = (LocalDate) row[0];
        LocalDate max = (LocalDate) row[1];
        long nulls = row[2] == null ? 0L : ((Long) row[2]);
        return new DateStats(min, max, nulls);
    }

    @Override
    public List<SportsObject> randomSample(int limit) {
        TypedQuery<SportsObject> q = em.createQuery("""
                select o from SportsObject o
                order by function('rand')
                """, SportsObject.class);
        q.setMaxResults(clamp(limit, 1, 200));
        return q.getResultList();
    }

    private static int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }
}

