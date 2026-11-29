package vn.order_tracking.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProductVariantRequest {
    @NotBlank
    @Size(max = 100)
    private String sku;

    @Size(max = 255)
    private String name;

    @Size(max = 100)
    private String color;

    @Size(max = 100)
    private String size;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal price;

    @NotNull
    @DecimalMin("0.001")
    private BigDecimal weightGrams;

    @Min(0)
    private Integer quantityOnHand = 0;

    private boolean active = true;
}
