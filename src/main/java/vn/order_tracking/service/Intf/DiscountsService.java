package vn.order_tracking.service.Intf;

import java.util.List;
import java.util.UUID;
import vn.order_tracking.dto.request.CreateDiscountRequest;
import vn.order_tracking.dto.request.UpdateDiscountRequest;
import vn.order_tracking.dto.response.DiscountResponse;

public interface DiscountsService {
    DiscountResponse create(CreateDiscountRequest request);
    List<DiscountResponse> getAll();
    DiscountResponse getById(UUID id);
    DiscountResponse update(UUID id, UpdateDiscountRequest request);
    void delete(UUID id);
}
