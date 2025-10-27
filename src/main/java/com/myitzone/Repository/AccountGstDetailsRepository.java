package com.myitzone.Repository;
import com.myitzone.entity.AccountGstDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountGstDetailsRepository extends JpaRepository<AccountGstDetails, Long> {
}
