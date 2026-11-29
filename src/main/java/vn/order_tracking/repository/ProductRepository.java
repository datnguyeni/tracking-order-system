package vn.order_tracking.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.order_tracking.entity.Products;

public interface ProductRepository extends JpaRepository<Products, UUID> {
    @EntityGraph(attributePaths = "productImages")
    List<Products> findAllBySeller_IdAndDeletedFalseOrderByCreatedAtDesc(UUID sellerId);

    @EntityGraph(attributePaths = "productImages")
    Optional<Products> findByIdAndDeletedFalse(UUID id);
}
