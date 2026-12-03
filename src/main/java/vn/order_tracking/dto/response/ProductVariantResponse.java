package vn.order_tracking.dto.response;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductVariantResponse {
    private UUID id;
    private String sku;
    private String name;
    private String color;
    private String size;
    private BigDecimal price;
    private BigDecimal weightGrams;
    private boolean active;
    private Integer quantityOnHand;
    private Integer quantityReserved;
    private Integer availableQuantity;
    private List<ProductImageResponse> images;
}
