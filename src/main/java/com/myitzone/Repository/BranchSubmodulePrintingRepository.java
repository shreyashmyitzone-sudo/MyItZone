package com.myitzone.Repository;
import com.myitzone.entity.BranchSubmodulePrinting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Repository
public interface BranchSubmodulePrintingRepository extends JpaRepository<BranchSubmodulePrinting, Long> {
    List<BranchSubmodulePrinting> findByBranchId(Long branchId);

    @Transactional
    void deleteByBranchId(Long branchId);

    @Transactional
    void deleteByBranchIdAndSubmoduleId(Long branchId, Long submoduleId);
}
