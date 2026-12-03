package vn.order_tracking.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import vn.order_tracking.dto.response.CartItemResponse;
import vn.order_tracking.dto.response.CartPricingResultResponse;
import vn.order_tracking.entity.Discounts;
import vn.order_tracking.entity.enums.DiscountType;
import vn.order_tracking.exception.AppException;
import vn.order_tracking.exception.ErrorCode;
import vn.order_tracking.service.Intf.CartPricingService;

@Service
public class CartPricingServiceImpl implements CartPricingService {

    @Override
    public CartPricingResultResponse calculate(List<CartItemResponse> items, Discounts selectedDiscount) {

            BigDecimal shippingFee = BigDecimal.valueOf(30000);

            BigDecimal subtotal = items.stream()
                    .map(CartItemResponse::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal discountTotal = selectedDiscount == null
                    ? BigDecimal.ZERO
                    : calculateDiscount(subtotal, selectedDiscount);

            BigDecimal total = subtotal
                    .subtract(discountTotal)
                    .max(BigDecimal.ZERO)
                    .add(shippingFee);

            return new CartPricingResultResponse(
                    subtotal,
                    discountTotal,
                    total
            );
    }


    private BigDecimal calculateDiscount(BigDecimal subtotal, Discounts discount) {
        Instant now = Instant.now();
        if (discount.isDeleted()
                || !discount.isActive()
                || now.isBefore(discount.getStartsAt())
                || !now.isBefore(discount.getEndsAt())
                || subtotal.compareTo(discount.getMinOrderAmount()) < 0) {
            throw new AppException(ErrorCode.INVALID_DISCOUNT);
        }

        BigDecimal discountAmount;
        if (discount.getDiscountType() == DiscountType.PERCENT) {
            discountAmount = subtotal.multiply(discount.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            discountAmount = discount.getDiscountValue();
        }

        if (discount.getMaxDiscountAmount() != null) {
            discountAmount = discountAmount.min(discount.getMaxDiscountAmount());
        }
        return discountAmount.min(subtotal).max(BigDecimal.ZERO);
    }
}
