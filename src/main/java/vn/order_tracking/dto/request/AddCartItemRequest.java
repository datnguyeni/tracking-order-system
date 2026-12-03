package vn.order_tracking.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddCartItemRequest {
    @NotNull
    private UUID productVariantId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
