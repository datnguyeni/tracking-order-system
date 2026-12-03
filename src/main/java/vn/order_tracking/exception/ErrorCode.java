package vn.order_tracking.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request"),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Unauthenticated"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Email or password is incorrect"),
    UNAUTHORIZED(HttpStatus.FORBIDDEN, "You do not have permission"),


    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    USER_ALREADY_EXISTS(HttpStatus.CONFLICT, "User already exists"),
    INVALID_DISCOUNT(HttpStatus.BAD_REQUEST, "Discount is invalid or not applicable"),
    DISCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "Discount not found"),
    DISCOUNT_CODE_EXISTS(HttpStatus.CONFLICT, "Discount code already exists"),
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "Product not found"),
    PRODUCT_IMAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "Product image not found"),
    PRODUCT_VARIANT_SKU_EXISTS(HttpStatus.CONFLICT, "Product variant SKU already exists"),
    CLOUDINARY_NOT_CONFIGURED(HttpStatus.SERVICE_UNAVAILABLE, "Cloudinary is not configured"),
    CLOUDINARY_OPERATION_FAILED(HttpStatus.BAD_GATEWAY, "Cloudinary operation failed"),


    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "Order not found");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
