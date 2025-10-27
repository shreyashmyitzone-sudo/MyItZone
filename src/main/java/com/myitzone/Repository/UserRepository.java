package com.myitzone.Repository;

import com.myitzone.entity.Company;
import com.myitzone.entity.Role;
import com.myitzone.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Page<User> findByCompany(Company company, Pageable pageable);

    Optional<User> findByUsernameAndRole(String username, Role role);

    // ✅ Search by username with optional search string
    @Query("SELECT u FROM User u WHERE u.company = :company AND " +
            "LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<User> searchByCompanyAndUsername(
            @Param("company") Company company,
            @Param("search") String search,
            Pageable pageable
    );

    boolean existsByUsername(String username);
}