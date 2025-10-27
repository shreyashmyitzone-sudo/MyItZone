package com.myitzone.Repository;
import com.myitzone.entity.Role;
import com.myitzone.entity.SuperAdminOne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;
@Repository
public interface SuperAdminOneRepository extends JpaRepository<SuperAdminOne, Long> {
    Optional<SuperAdminOne> findByUsername(String username);
    Optional<SuperAdminOne> findByEmail(String email);
    boolean existsByRole(Role role);
}
