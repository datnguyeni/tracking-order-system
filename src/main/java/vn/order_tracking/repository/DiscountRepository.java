package vn.order_tracking.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.order_tracking.entity.Discounts;

public interface DiscountRepository extends JpaRepository<Discounts, UUID> {
    List<Discounts> findAllByDeletedFalseOrderByCreatedAtDesc();
    Optional<Discounts> findByIdAndDeletedFalse(UUID id);
    Optional<Discounts> findByCodeIgnoreCaseAndDeletedFalse(String code);
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);
}
