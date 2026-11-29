package vn.order_tracking.dto.response;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductImageResponse {
    private UUID id;
    private String imageUrl;
    private String altText;
    private Integer sortOrder;
    private boolean isPrimary;
}
