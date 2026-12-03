package vn.order_tracking.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.order_tracking.dto.request.CreateDiscountRequest;
import vn.order_tracking.dto.request.UpdateDiscountRequest;
import vn.order_tracking.dto.response.BaseResponse;
import vn.order_tracking.dto.response.DiscountResponse;
import vn.order_tracking.service.Intf.DiscountsService;

@RestController
@RequestMapping("/api/discounts")
@RequiredArgsConstructor
public class DiscountController {
    private final DiscountsService discountsService;

    @PostMapping
    public BaseResponse<DiscountResponse> create(@Valid @RequestBody CreateDiscountRequest request) {
        return BaseResponse.ofCreated(discountsService.create(request));
    }

    @GetMapping
    public BaseResponse<List<DiscountResponse>> getAll() {
        return BaseResponse.ofSuccess(discountsService.getAll());
    }

    @GetMapping("/{id}")
    public BaseResponse<DiscountResponse> getById(@PathVariable UUID id) {
        return BaseResponse.ofSuccess(discountsService.getById(id));
    }

    @PutMapping("/{id}")
    public BaseResponse<DiscountResponse> update(@PathVariable UUID id,
                                                @Valid @RequestBody UpdateDiscountRequest request) {
        return BaseResponse.ofSuccess(discountsService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public BaseResponse<Void> delete(@PathVariable UUID id) {
        discountsService.delete(id);
        return BaseResponse.ofMessage("Đã xóa discount");
    }
}
