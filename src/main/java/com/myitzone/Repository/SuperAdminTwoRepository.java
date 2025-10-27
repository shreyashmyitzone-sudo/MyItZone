package com.myitzone.Repository;

import com.myitzone.entity.SuperAdminTwo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SuperAdminTwoRepository extends JpaRepository<SuperAdminTwo, Long> {

    // Find by username, simple query
    Optional<SuperAdminTwo> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<SuperAdminTwo> findByUsernameAndCurrentCompanySlug(String username, String currentCompanySlug);

    // Fetch SA2 with assigned companies safely using DISTINCT
    @Query("SELECT DISTINCT sa2 FROM SuperAdminTwo sa2 LEFT JOIN FETCH sa2.assignedCompanies WHERE sa2.username = :username")
    Optional<SuperAdminTwo> findByUsernameWithCompanies(@Param("username") String username);

    // Since there's only one SA2 in the project, get the first one
    Optional<SuperAdminTwo> findFirstByOrderByIdAsc();

    // Fetch SA2 by assigned company safely using DISTINCT
    @Query("SELECT DISTINCT sa2 FROM SuperAdminTwo sa2 JOIN sa2.assignedCompanies c WHERE c = :companySlug")
    Optional<SuperAdminTwo> findByAssignedCompanySlug(@Param("companySlug") String companySlug);

    // Corrected version: Use @Query to fetch all SA2 by assigned company
    @Query("SELECT DISTINCT sa2 FROM SuperAdminTwo sa2 JOIN sa2.assignedCompanies c WHERE c = :companySlug")
    List<SuperAdminTwo> findAllByAssignedCompanySlug(@Param("companySlug") String companySlug);
}