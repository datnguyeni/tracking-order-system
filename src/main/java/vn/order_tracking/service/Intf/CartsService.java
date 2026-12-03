package vn.order_tracking.service.Intf;

import vn.order_tracking.dto.request.AddCartItemRequest;
import vn.order_tracking.dto.response.CartResponse;

public interface CartsService {
    CartResponse getCurrentCart(String email);
    CartResponse addItem(String email, AddCartItemRequest request);
}
