package vn.order_tracking.service;

import java.math.BigDecimal;

public record CartPricingResult(
        BigDecimal subtotal,
        BigDecimal discountTotal,
        BigDecimal total) {
}
