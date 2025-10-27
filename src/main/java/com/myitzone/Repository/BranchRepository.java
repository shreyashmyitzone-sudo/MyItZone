package com.myitzone.Repository;

import com.myitzone.entity.Branch;
import com.myitzone.entity.BranchPrintingDetails;
import com.myitzone.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    boolean existsByBranchName(String branchName);

    boolean existsByBranchNameAndCompany(String branchName, Company company);

    List<Branch> findByCompany(Company company);

    boolean existsByCompanyAndBranchName(Company company, String branchName);

    List<Branch> findByCompanyAndDefaultBranchTrue(Company company);
}
