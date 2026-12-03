package vn.order_tracking.service.Intf;

import java.util.List;
import vn.order_tracking.dto.response.CartItemResponse;
import vn.order_tracking.dto.response.CartPricingResultResponse;
import vn.order_tracking.entity.Discounts;

public interface CartPricingService {
    CartPricingResultResponse calculate(List<CartItemResponse> items, Discounts selectedDiscount);
}
