package com.myitzone.Repository;

import com.myitzone.entity.BranchPrintingDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BranchPrintingDetailsRepository extends JpaRepository<BranchPrintingDetails, Long> {}

