package com.ua.runstore.repository;

import com.ua.runstore.domain.RunningGear;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryGearRepository implements GearRepository {

    private final Map<Long, RunningGear> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public List<RunningGear> search(String category, BigDecimal minPrice, BigDecimal maxPrice, String q) {
        return storage.values().stream()
                .filter(g -> category == null || category.isBlank()
                        || (g.getCategory() != null && g.getCategory().equalsIgnoreCase(category)))
                .filter(g -> minPrice == null || (g.getPrice() != null && g.getPrice().compareTo(minPrice) >= 0))
                .filter(g -> maxPrice == null || (g.getPrice() != null && g.getPrice().compareTo(maxPrice) <= 0))
                .filter(g -> q == null || q.isBlank()
                        || (g.getTitle() != null && g.getTitle().toLowerCase().contains(q.toLowerCase())))
                .sorted(Comparator.comparing(RunningGear::getId))
                .toList();
    }

    @Override
    public List<String> findCategories() {
        return storage.values().stream()
                .map(RunningGear::getCategory)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public Optional<RunningGear> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    @Override
    public RunningGear save(RunningGear gear) {
        if (gear.getId() == null) {
            gear.setId(idGenerator.getAndIncrement());
        }
        storage.put(gear.getId(), gear);
        return gear;
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }

    @Override
    public void deleteAll() {
        storage.clear();
        idGenerator.set(1);
    }

    @Override
    public long count() {
        return storage.size();
    }
}
