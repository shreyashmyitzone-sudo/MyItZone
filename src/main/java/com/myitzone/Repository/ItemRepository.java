package com.myitzone.Repository;

import com.myitzone.entity.Item;
import com.myitzone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.stereotype.Repository;
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByModuleNameAndSubModuleName(String moduleName, String subModuleName);
    List<Item> findByCreatedBy(User user);
}
