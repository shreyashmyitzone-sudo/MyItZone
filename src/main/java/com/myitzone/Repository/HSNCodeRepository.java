package com.myitzone.Repository;
import com.myitzone.entity.HSNCode;
import com.myitzone.entity.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface HSNCodeRepository extends JpaRepository<HSNCode, Long> {

    Optional<HSNCode> findByHsnCode(Long hsnCode);

    // Search by exact hsnCode OR description (containing)
    Page<HSNCode> findByHsnCodeOrDescriptionContainingIgnoreCase(Long hsnCode, String description, Pageable pageable);

    // Search by description only
    Page<HSNCode> findByDescriptionContainingIgnoreCase(String description, Pageable pageable);

    @Query("SELECT h FROM HSNCode h WHERE " +
            "CAST(h.hsnCode AS string) LIKE CONCAT('%', :search, '%') OR " +
            "UPPER(h.description) LIKE UPPER(CONCAT('%', :search, '%'))")
    Page<HSNCode> searchHSN(@Param("search") String search, Pageable pageable);

    Optional<HSNCode> findFirstByItemType(ItemType itemType);

    List<HSNCode> findByItemType(ItemType itemType);
}
