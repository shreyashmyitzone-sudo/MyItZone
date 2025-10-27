package com.myitzone.Repository;

import com.myitzone.entity.AppModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface ModuleRepository extends JpaRepository<AppModule, Long> {
    Optional<AppModule> findFirstByNameIgnoreCase(String name);
    boolean existsByName(String name); // ✅ Check uniqueness
    Optional<AppModule> findByName(String name);

    List<AppModule> findByNameIgnoreCase(String name);

    Page<AppModule> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<AppModule> findFirstByName(String name); // ensures a single result
}