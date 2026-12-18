package com.lostfound.system.repository;
import com.lostfound.system.entity.Item;
import com.lostfound.system.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ItemRepository extends JpaRepository<Item,Long> {
 List<Item> findByStatus(ItemStatus status);
 List<Item> findByTypeAndStatus(ItemType type, ItemStatus status);
 List<Item> findByOwnerId(Long ownerId);
 List<Item> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title,String description);
}
