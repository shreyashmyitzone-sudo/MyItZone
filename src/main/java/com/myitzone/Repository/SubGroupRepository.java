package com.myitzone.Repository;
import com.myitzone.entity.SubGroup;
import com.myitzone.entity.AppGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubGroupRepository extends JpaRepository<SubGroup, Long> {
    Page<SubGroup> findByAppGroup(AppGroup appGroup, Pageable pageable);

    Optional<SubGroup> findFirstByNameAndAppGroup(String name, AppGroup appGroup);

    Page<SubGroup> findByAppGroupAndNameContainingIgnoreCase(AppGroup group, String name, Pageable pageable);

    Optional<SubGroup> findByIdAndAppGroup(Long id, AppGroup appGroup);
}
