package vn.order_tracking.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.order_tracking.entity.Orders;

public interface OrdersRepository extends JpaRepository<Orders, UUID> {
}
