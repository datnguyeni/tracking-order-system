package vn.order_tracking.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import vn.order_tracking.entity.enums.DiscountType;

@Getter
@Setter
public class CreateDiscountRequest {
    @NotBlank
    @Size(max = 50)
    private String code;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull
    private DiscountType discountType;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal discountValue;

    @DecimalMin(value = "0.01")
    private BigDecimal maxDiscountAmount;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal minOrderAmount = BigDecimal.ZERO;

    @NotNull
    private Instant startsAt;

    @NotNull
    private Instant endsAt;

    @Min(1)
    private Integer usageLimit;

    @Min(1)
    private Integer perUserLimit;

    private boolean active = true;
}
