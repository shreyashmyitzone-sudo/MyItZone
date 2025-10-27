package com.myitzone.Repository;
import com.myitzone.entity.Company;
import com.myitzone.entity.CompanyRepresentative;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface CompanyRepresentativeRepository extends JpaRepository<CompanyRepresentative, Long> {

    Optional<CompanyRepresentative> findByEmail(String email);

    Optional<CompanyRepresentative> findByUsername(String username);

    List<CompanyRepresentative> findByCompanyName(String companyName);

    // Fetch representatives who have not made any purchases (no enquiries)
    @Query("SELECT r FROM CompanyRepresentative r WHERE r.id NOT IN (SELECT e.representative.id FROM Enquiry e)")
    List<CompanyRepresentative> findPotentialCustomers();

    List<CompanyRepresentative> findByCompany(Company company);

}
