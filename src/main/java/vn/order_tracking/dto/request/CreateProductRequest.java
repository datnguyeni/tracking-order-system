package vn.order_tracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import vn.order_tracking.entity.enums.ProductStatus;

@Getter
@Setter
public class CreateProductRequest {
    @NotBlank
    @Size(max = 255)
    private String name;

    private String description;

    private ProductStatus status = ProductStatus.DRAFT;


}
