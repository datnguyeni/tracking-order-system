package vn.order_tracking.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import lombok.extern.log4j.Log4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.order_tracking.dto.request.ConfirmOrderRequest;
import vn.order_tracking.dto.response.CartItemResponse;
import vn.order_tracking.dto.response.CartPricingResultResponse;
import vn.order_tracking.dto.response.OrderConfirmationResponse;
import vn.order_tracking.entity.CartItems;
import vn.order_tracking.entity.Carts;
import vn.order_tracking.entity.Discounts;
import vn.order_tracking.entity.OrderDiscounts;
import vn.order_tracking.entity.OrderItems;
import vn.order_tracking.entity.Orders;
import vn.order_tracking.entity.ProductVariants;
import vn.order_tracking.entity.User;
import vn.order_tracking.entity.enums.CartStatus;
import vn.order_tracking.entity.enums.OrderPaymentStatus;
import vn.order_tracking.entity.enums.OrderStatus;
import vn.order_tracking.exception.AppException;
import vn.order_tracking.exception.ErrorCode;
import vn.order_tracking.mapper.CartMapper;
import vn.order_tracking.repository.CartRepository;
import vn.order_tracking.repository.DiscountRepository;
import vn.order_tracking.repository.OrdersRepository;
import vn.order_tracking.repository.UserRepository;
import vn.order_tracking.service.Intf.CartPricingService;
import vn.order_tracking.service.Intf.OrdersService;

@Service
@RequiredArgsConstructor
@Log
public class OrderServiceImpl implements OrdersService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private final CartRepository cartRepository;
    private final DiscountRepository discountRepository;
    private final OrdersRepository ordersRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;
    private final CartPricingService cartPricingService;

    @Override
    @Transactional(readOnly = true)
    public CartPricingResultResponse calculate(String email, String discountCode) {
        Carts cart = getActiveCart(email);
        List<CartItemResponse> items = activeItems(cart);
        return cartPricingService.calculate(items, findDiscount(discountCode));
    }

    @Override
    @Transactional
    public OrderConfirmationResponse confirm(String email, ConfirmOrderRequest request) {
        Carts cart = getActiveCart(email);
        List<CartItems> items = cart.getCartItems()
                .stream()
                .filter(item -> !item.isDeleted())
                .toList();
        if (items.isEmpty()) throw new AppException(ErrorCode.INVALID_REQUEST, "Cart is empty");

        List<User> sellers = items.stream()
                .map(item -> item.getProductVariant().getProduct().getSeller())
                .distinct()
                .toList();
        if (sellers.size() != 1) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Cart items must belong to one seller");
        }

        List<CartItemResponse> responseItems = items.stream().map(cartMapper::toItemResponse).toList();

        Discounts discount = findDiscount(request.getDiscountCode());

        CartPricingResultResponse pricing = cartPricingService.calculate(responseItems, discount);

        User buyer = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Instant now = Instant.now();
        Orders order = new Orders();
        order.setOrderNumber("ORD-" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC).format(now)
                + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        order.setBuyer(buyer);
        order.setSeller(sellers.get(0));
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(OrderPaymentStatus.UNPAID);
        order.setSubtotal(pricing.getSubtotal());
        order.setDiscountTotal(pricing.getDiscountTotal());
        // Pricing already includes shipping; store its amount separately to satisfy
        // grand_total = subtotal - discount_total + shipping_fee.
        BigDecimal shippingFee = pricing.getTotal()
                .subtract(pricing.getSubtotal())
                .add(pricing.getDiscountTotal());
        order.setShippingFee(shippingFee);
        order.setGrandTotal(pricing.getTotal());
        order.setPlacedAt(now);
        order.setRecipientName(request.getRecipientName());
        order.setRecipientPhone(request.getRecipientPhone());
        order.setShippingAddressLine(request.getShippingAddressLine());
        order.setShippingWard(request.getShippingWard());
        order.setShippingDistrict(request.getShippingDistrict());
        order.setShippingProvince(request.getShippingProvince());
        order.setShippingCountryCode(request.getShippingCountryCode() == null ? "VN" : request.getShippingCountryCode());
        order.setShippingPostalCode(request.getShippingPostalCode());
        order.setCustomerNote(request.getCustomerNote());

        for (CartItems cartItem : items) {
            ProductVariants variant = cartItem.getProductVariant();
            OrderItems orderItem = new OrderItems();
            orderItem.setOrder(order);
            orderItem.setProductVariant(variant);
            orderItem.setProductName(variant.getProduct().getName());
            orderItem.setVariantName(variant.getName());
            orderItem.setSku(variant.getSku());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(variant.getPrice());
            orderItem.setWeightGrams(variant.getWeightGrams());

            order.getOrderItems().add(orderItem);
        }

        if (discount != null && pricing.getDiscountTotal().compareTo(ZERO) > 0) {
            // tru discount di 1
            if (discount.getUsageLimit() != null && discount.getUsageLimit() > 0) {
                discount.setUsageLimit(discount.getUsageLimit() - 1);
                discountRepository.save(discount);
            }

            OrderDiscounts orderDiscount = new OrderDiscounts();
            orderDiscount.setOrder(order);
            orderDiscount.setDiscount(discount);
            orderDiscount.setDiscountCode(discount.getCode());
            orderDiscount.setDiscountType(discount.getDiscountType());
            orderDiscount.setDiscountValue(discount.getDiscountValue());
            orderDiscount.setDiscountAmount(pricing.getDiscountTotal());
            order.getOrderDiscounts().add(orderDiscount);
        }


        Orders saved = ordersRepository.save(order);
        cart.setStatus(CartStatus.CHECKED_OUT);
        cartRepository.save(cart);
        return new OrderConfirmationResponse(saved.getId(), saved.getOrderNumber(), saved.getSubtotal(),
                saved.getDiscountTotal(), saved.getShippingFee(), saved.getGrandTotal());
    }



    private Carts getActiveCart(String email) {
        return cartRepository.findByUser_EmailAndStatusAndDeletedFalse(email, CartStatus.ACTIVE)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_REQUEST, "Active cart not found"));
    }

    private List<CartItemResponse> activeItems(Carts cart) {
        return cart.getCartItems().stream().filter(item -> !item.isDeleted()).map(cartMapper::toItemResponse).toList();
    }

    private Discounts findDiscount(String code) {
        if (code == null || code.isBlank()) return null;
        return discountRepository.findByCodeIgnoreCaseAndDeletedFalse(code.trim())
                .orElseThrow(() -> new AppException(ErrorCode.DISCOUNT_NOT_FOUND));
    }
}
