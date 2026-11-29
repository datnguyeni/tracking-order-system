package vn.order_tracking.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import vn.order_tracking.entity.enums.ProductStatus;

@Getter
@Setter
public class ProductResponse {
    private UUID id;
    private UUID sellerId;
    private String name;
    private String description;
    private ProductStatus status;
    private Instant createdAt;
    private Instant updatedAt;
    private List<ProductImageResponse> images;
    private List<ProductVariantResponse> variants;
}
