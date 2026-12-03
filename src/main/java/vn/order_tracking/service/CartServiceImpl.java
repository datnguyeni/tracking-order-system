package vn.order_tracking.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.order_tracking.dto.response.CartItemResponse;
import vn.order_tracking.dto.response.CartPricingResultResponse;
import vn.order_tracking.dto.response.CartResponse;
import vn.order_tracking.dto.request.AddCartItemRequest;
import vn.order_tracking.entity.CartItems;
import vn.order_tracking.entity.Carts;
import vn.order_tracking.entity.Inventories;
import vn.order_tracking.entity.ProductVariants;
import vn.order_tracking.entity.User;
import vn.order_tracking.entity.enums.CartStatus;
import vn.order_tracking.entity.enums.ProductStatus;
import vn.order_tracking.exception.AppException;
import vn.order_tracking.exception.ErrorCode;
import vn.order_tracking.mapper.CartMapper;
import vn.order_tracking.repository.CartRepository;
import vn.order_tracking.repository.InventoryRepository;
import vn.order_tracking.repository.ProductVariantRepository;
import vn.order_tracking.repository.UserRepository;
import vn.order_tracking.service.Intf.CartPricingService;
import vn.order_tracking.service.Intf.CartsService;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartsService {
    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final CartPricingService cartPricingService;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCurrentCart(String email) {
        Carts cart = cartRepository
                .findByUser_EmailAndStatusAndDeletedFalse(email, CartStatus.ACTIVE)
                .orElse(null);
        if (cart == null) {
            return cartMapper.emptyCart();
        }

        List<CartItemResponse> items = cartMapper.toItemResponses(cart.getCartItems());
        CartPricingResultResponse pricing = cartPricingService.calculate(items, null);
        return cartMapper.toCartResponse(cart, items, pricing);
    }

    @Override
    @Transactional
    public CartResponse addItem(String email, AddCartItemRequest request) {
        ProductVariants variant = productVariantRepository.findByIdAndDeletedFalse(request.getProductVariantId())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_REQUEST, "Product variant not found"));

        if (!variant.isActive() || variant.getProduct().isDeleted()
                || variant.getProduct().getStatus() != ProductStatus.ACTIVE) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Product is not available");
        }

        Inventories inventory = inventoryRepository.findByProductVariant_IdAndDeletedFalse(variant.getId())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_REQUEST, "Product is out of stock"));

        int available = inventory.getQuantityOnHand() - inventory.getQuantityReserved();
        if (available <= 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Product is out of stock");
        }

        var activeCart = cartRepository.findByUser_EmailAndStatusAndDeletedFalse(email, CartStatus.ACTIVE);
        Carts cart;
        if (activeCart.isPresent()) {
            cart = activeCart.get();
        } else {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
            cart = new Carts();
            cart.setUser(user);
            cart.setStatus(CartStatus.ACTIVE);
        }

        CartItems existing = cart.getCartItems().stream()
                .filter(item -> !item.isDeleted() && item.getProductVariant().getId().equals(variant.getId()))
                .findFirst().orElse(null);
        long updatedQuantity = (long) request.getQuantity() + (existing == null ? 0 : existing.getQuantity());
        if (updatedQuantity > available) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Requested quantity exceeds available stock");
        }
        if (existing == null) {
            CartItems item = new CartItems();
            item.setCart(cart);
            item.setProductVariant(variant);
            item.setQuantity(request.getQuantity());
            cart.getCartItems().add(item);
        } else {
            existing.setQuantity((int) updatedQuantity);
        }

        if (activeCart.isEmpty()) {
            cartRepository.save(cart);
        }

        List<CartItemResponse> items = cartMapper.toItemResponses(cart.getCartItems());
        CartPricingResultResponse pricing = cartPricingService.calculate(items, null);
        return cartMapper.toCartResponse(cart, items, pricing);
    }


}
