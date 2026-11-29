package vn.order_tracking.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.order_tracking.dto.response.CartItemResponse;
import vn.order_tracking.dto.response.CartResponse;
import vn.order_tracking.entity.Carts;
import vn.order_tracking.entity.enums.CartStatus;
import vn.order_tracking.mapper.CartMapper;
import vn.order_tracking.repository.CartRepository;
import vn.order_tracking.service.Intf.CartsService;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartsService {
    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final CartPricingService cartPricingService;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCurrentCart(String email) {
        Carts cart = cartRepository
                .findByUser_EmailAndStatusAndDeletedFalse(email, CartStatus.ACTIVE)
                .orElse(null);
        if (cart == null) {
            return cartMapper.emptyCart();
        }

        List<CartItemResponse> items = cart.getCartItems().stream()
                .filter(item -> !item.isDeleted())
                .map(cartMapper::toItemResponse)
                .toList();
        CartPricingResult pricing = cartPricingService.calculate(items, null);
        return cartMapper.toCartResponse(cart, items, pricing);
    }
}
