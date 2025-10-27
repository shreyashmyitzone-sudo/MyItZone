package com.myitzone.Repository;

import com.myitzone.entity.AppModule;
import com.myitzone.entity.SubModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubModuleRepository extends JpaRepository<SubModule, Long> {

    boolean existsByNameAndParentModule(String name, AppModule parentModule);

    List<SubModule> findByParentModule(AppModule parentModule);

    Optional<SubModule> findByName(String name);

    Optional<SubModule> findByNameAndParentModule(String name, AppModule parentModule);

    Optional<SubModule> findByNameAndParentModule_Name(String subModuleName, String parentModuleName);

    void deleteAllByParentModule(AppModule parentModule);

    // Optional for search
    List<SubModule> findByNameContainingIgnoreCaseAndParentModule(String name, AppModule parentModule);
}
