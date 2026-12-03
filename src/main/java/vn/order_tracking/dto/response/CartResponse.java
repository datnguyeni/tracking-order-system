package vn.order_tracking.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.order_tracking.entity.enums.CartStatus;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CartResponse {
    private UUID cartId;
    private CartStatus status;
    private List<CartItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal discountTotal;
    private BigDecimal total;
}
