package vn.order_tracking.repository;

import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.order_tracking.entity.ProductVariants;

public interface ProductVariantRepository extends JpaRepository<ProductVariants, UUID> {
    boolean existsBySku(String sku);
    List<ProductVariants> findAllByProduct_IdAndDeletedFalseOrderBySkuAsc(UUID productId);
}
