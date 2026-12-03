package vn.order_tracking.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.order_tracking.entity.Carts;
import vn.order_tracking.entity.enums.CartStatus;

public interface CartRepository extends JpaRepository<Carts, UUID> {
    @EntityGraph(attributePaths = {
            "cartItems",
            "cartItems.productVariant",
            "cartItems.productVariant.product"
    })

    Optional<Carts> findByUser_EmailAndStatusAndDeletedFalse(String email, CartStatus status);
}
