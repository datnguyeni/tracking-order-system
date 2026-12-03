package vn.order_tracking.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CartPricingResultResponse {
    private BigDecimal subtotal;
    private BigDecimal discountTotal;
    private BigDecimal total;
}
