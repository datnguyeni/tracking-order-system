package vn.order_tracking.service.Intf;

import vn.order_tracking.dto.request.ConfirmOrderRequest;
import vn.order_tracking.dto.response.CartPricingResultResponse;
import vn.order_tracking.dto.response.OrderConfirmationResponse;

public interface OrdersService {
    CartPricingResultResponse calculate(String email, String discountCode);
    OrderConfirmationResponse confirm(String email, ConfirmOrderRequest request);
}
