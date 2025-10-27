package com.myitzone.Repository;
import com.myitzone.entity.AccountContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AccountContactRepository extends JpaRepository<AccountContact, Long> {
    List<AccountContact> findByAccountId(Long accountId);
}