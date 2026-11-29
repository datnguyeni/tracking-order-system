package vn.order_tracking.service.Intf;

import vn.order_tracking.dto.response.CartResponse;

public interface CartsService {
    CartResponse getCurrentCart(String email);
}
