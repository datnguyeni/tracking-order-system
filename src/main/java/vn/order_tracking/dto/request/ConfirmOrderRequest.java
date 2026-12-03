package vn.order_tracking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfirmOrderRequest {
    @Size(max = 50)
    private String discountCode;

    @NotBlank @Size(max = 150)
    private String recipientName;
    @NotBlank @Size(max = 30)
    private String recipientPhone;
    @NotBlank @Size(max = 500)
    private String shippingAddressLine;
    @Size(max = 150)
    private String shippingWard;
    @Size(max = 150)
    private String shippingDistrict;
    @NotBlank @Size(max = 150)
    private String shippingProvince;
    @Size(max = 2)
    private String shippingCountryCode = "VN";
    @Size(max = 20)
    private String shippingPostalCode;
    @Size(max = 1000)
    private String customerNote;
}
