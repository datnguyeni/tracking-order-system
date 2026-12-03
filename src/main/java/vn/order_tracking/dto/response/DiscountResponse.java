package vn.order_tracking.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import vn.order_tracking.entity.enums.DiscountType;

@Getter
@Setter
public class DiscountResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private DiscountType discountType;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountAmount;
    private BigDecimal minOrderAmount;
    private Instant startsAt;
    private Instant endsAt;
    private Integer usageLimit;
    private Integer perUserLimit;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
