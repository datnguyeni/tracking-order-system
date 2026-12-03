package vn.order_tracking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.order_tracking.dto.response.BaseResponse;
import vn.order_tracking.dto.request.AddCartItemRequest;
import vn.order_tracking.dto.response.CartResponse;
import vn.order_tracking.service.Intf.CartsService;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartsService cartsService;

    @GetMapping
    public BaseResponse<CartResponse> getCurrentCart(@AuthenticationPrincipal UserDetails userDetails) {
        return BaseResponse.ofSuccess(cartsService.getCurrentCart(userDetails.getUsername()));
    }

    @PostMapping("/items")
    public BaseResponse<CartResponse> addItem(@AuthenticationPrincipal UserDetails userDetails,
                                              @Valid @RequestBody AddCartItemRequest request) {
        return BaseResponse.ofSuccess(cartsService.addItem(userDetails.getUsername(), request));
    }
}
