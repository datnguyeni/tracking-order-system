package vn.order_tracking.repository;

import java.util.UUID;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.order_tracking.entity.Inventories;

public interface InventoryRepository extends JpaRepository<Inventories, UUID> {
    List<Inventories> findAllByProductVariant_IdInAndDeletedFalse(Collection<UUID> variantIds);
}
