package vn.order_tracking.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.order_tracking.dto.response.CartItemResponse;
import vn.order_tracking.dto.response.CartPricingResultResponse;
import vn.order_tracking.dto.response.CartResponse;
import vn.order_tracking.entity.CartItems;
import vn.order_tracking.entity.Carts;
import vn.order_tracking.entity.enums.CartStatus;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "productName", source = "productVariant.product.name")
    @Mapping(target = "variantName", source = "productVariant.name")
    @Mapping(target = "sku", source = "productVariant.sku")
    @Mapping(target = "color", source = "productVariant.color")
    @Mapping(target = "size", source = "productVariant.size")
    @Mapping(target = "unitPrice", source = "productVariant.price")
    @Mapping(target = "subtotal", expression =
            "java(item.getProductVariant().getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())))")
    CartItemResponse toItemResponse(CartItems item);

    default List<CartItemResponse> toItemResponses(List<CartItems> cartItems) {
        return cartItems.stream()
                .filter(item -> !item.isDeleted())
                .map(this::toItemResponse)
                .toList();
    }



    @Mapping(target = "cartId", source = "cart.id")
    @Mapping(target = "status", source = "cart.status")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "subtotal", source = "pricing.subtotal")
    @Mapping(target = "discountTotal", source = "pricing.discountTotal")
    @Mapping(target = "total", source = "pricing.total")
    CartResponse toCartResponse(Carts cart, List<CartItemResponse> items, CartPricingResultResponse pricing);

    default CartResponse emptyCart() {
        return new CartResponse(null, CartStatus.ACTIVE, List.of(),
                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO);
    }
}
