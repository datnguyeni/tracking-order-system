package vn.order_tracking.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CalculateOrderRequest {
    @Size(max = 50)
    private String discountCode;
}
