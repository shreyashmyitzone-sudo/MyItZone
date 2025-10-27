package com.myitzone.Repository;
import com.myitzone.entity.UserRightsOverride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRightsOverrideRepository extends JpaRepository<UserRightsOverride, Long> {

    // Find specific override for user + submodule
    Optional<UserRightsOverride> findByUserIdAndSubModuleName(Long userId, String subModuleName);
}
