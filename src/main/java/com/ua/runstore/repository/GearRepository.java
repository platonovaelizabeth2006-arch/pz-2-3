package com.ua.runstore.repository;

import com.ua.runstore.domain.RunningGear;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface GearRepository {
    List<RunningGear> search(String category, BigDecimal minPrice, BigDecimal maxPrice, String q);
    List<String> findCategories();
    Optional<RunningGear> findById(Long id);
    boolean existsById(Long id);
    RunningGear save(RunningGear gear);
    void deleteById(Long id);
    void deleteAll();
    long count();
}
