package vn.order_tracking.repository;

import java.util.UUID;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.order_tracking.entity.Inventories;

public interface InventoryRepository extends JpaRepository<Inventories, UUID> {
    List<Inventories> findAllByProductVariant_IdInAndDeletedFalse(Collection<UUID> variantIds);
    Optional<Inventories> findByProductVariant_IdAndDeletedFalse(UUID variantId);
}
