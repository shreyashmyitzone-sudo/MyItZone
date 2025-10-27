package com.myitzone.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.myitzone.entity.AppGroup;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<AppGroup, Long> {

    Optional<AppGroup> findFirstByNameAndSubModuleName(String name, String subModuleName);

    Page<AppGroup> findBySubModuleName(String subModuleName, Pageable pageable);  // <-- added

    Page<AppGroup> findByNameContainingIgnoreCase(String name, Pageable pageable);

    List<AppGroup> findByCompany_Id(Long companyId);
}
