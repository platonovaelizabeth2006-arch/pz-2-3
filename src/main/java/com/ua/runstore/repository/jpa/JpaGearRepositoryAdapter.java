package com.ua.runstore.repository.jpa;

import com.ua.runstore.domain.RunningGear;
import com.ua.runstore.repository.GearRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaGearRepositoryAdapter implements GearRepository {

    private final GearJpaRepository jpa;

    public JpaGearRepositoryAdapter(GearJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<RunningGear> search(String category, BigDecimal minPrice, BigDecimal maxPrice, String q) {
        String categoryPattern = (category == null || category.isBlank())
                ? null
                : category.trim().toLowerCase();
        String qPattern = (q == null || q.isBlank())
                ? null
                : "%" + q.trim().toLowerCase() + "%";

        return jpa.search(categoryPattern, minPrice, maxPrice, qPattern);
    }

    @Override
    public List<String> findCategories() {
        return jpa.findDistinctCategories();
    }

    @Override
    public Optional<RunningGear> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public RunningGear save(RunningGear gear) {
        return jpa.save(gear);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }

    @Override
    public long count() {
        return jpa.count();
    }
}
