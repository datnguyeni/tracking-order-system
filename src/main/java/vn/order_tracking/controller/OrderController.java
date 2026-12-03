package vn.order_tracking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.order_tracking.dto.request.CalculateOrderRequest;
import vn.order_tracking.dto.request.ConfirmOrderRequest;
import vn.order_tracking.dto.response.BaseResponse;
import vn.order_tracking.dto.response.CartPricingResultResponse;
import vn.order_tracking.dto.response.OrderConfirmationResponse;
import vn.order_tracking.service.Intf.OrdersService;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrdersService ordersService;

    @PostMapping("/calculate")
    public BaseResponse<CartPricingResultResponse> calculate(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CalculateOrderRequest request) {
        return BaseResponse.ofSuccess(ordersService.calculate(userDetails.getUsername(), request.getDiscountCode()));
    }

    @PostMapping("/confirm")
    public BaseResponse<OrderConfirmationResponse> confirm(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ConfirmOrderRequest request) {
        return BaseResponse.ofCreated(ordersService.confirm(userDetails.getUsername(), request));
    }
}
