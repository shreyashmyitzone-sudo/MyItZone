package com.myitzone.Repository;
import com.myitzone.entity.Company;
import com.myitzone.entity.CompanyAdmin;
import com.myitzone.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface CompanyAdminRepository extends JpaRepository<CompanyAdmin, Long> {
    Optional<CompanyAdmin> findByUsername(String username);
    Optional<CompanyAdmin> findFirstByCompany_Id(Long companyId);
    // ✅ New method: fetch CompanyAdmin along with their Company to avoid lazy-loading
    @Query("SELECT ca FROM CompanyAdmin ca JOIN FETCH ca.company WHERE ca.username = :username")
    Optional<CompanyAdmin> findByUsernameWithCompany(@Param("username") String username);

    Optional<CompanyAdmin> findByCompany(Company company);

    Optional<CompanyAdmin> findFirstByCompany_UrlSlug(String companySlug);
}
