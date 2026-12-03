package vn.order_tracking.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.order_tracking.dto.request.CreateProductRequest;
import vn.order_tracking.dto.request.CreateProductVariantRequest;
import vn.order_tracking.dto.request.UpdateProductRequest;
import vn.order_tracking.dto.response.BaseResponse;
import vn.order_tracking.dto.response.ProductImageResponse;
import vn.order_tracking.dto.response.ProductResponse;
import vn.order_tracking.dto.response.ProductVariantResponse;
import vn.order_tracking.service.Intf.ProductsService;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductsService productsService;

    @PostMapping
    public BaseResponse<ProductResponse> createProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateProductRequest request) {
        return BaseResponse.ofCreated(productsService.createProduct(userDetails.getUsername(), request));
    }

    @GetMapping
    public BaseResponse<List<ProductResponse>> getMyProducts(@AuthenticationPrincipal UserDetails userDetails) {
        return BaseResponse.ofSuccess(productsService.getMyProducts(userDetails.getUsername()));
    }

    @GetMapping("/{productId}")
    public BaseResponse<ProductResponse> getProduct(@AuthenticationPrincipal UserDetails userDetails,
                                                     @PathVariable UUID productId) {
        return BaseResponse.ofSuccess(productsService.getProduct(userDetails.getUsername(), productId));
    }

    @PutMapping("/{productId}")
    public BaseResponse<ProductResponse> updateProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateProductRequest request) {
        return BaseResponse.ofSuccess(productsService.updateProduct(userDetails.getUsername(), productId, request));
    }

    @PostMapping(value = "/{productId}/variants", consumes = "application/json")
    public BaseResponse<ProductVariantResponse> createVariant(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID productId,
            @Valid @RequestBody CreateProductVariantRequest request) {
        return BaseResponse.ofCreated(
                productsService.createVariant(userDetails.getUsername(), productId, request, List.of()));
    }

    @PostMapping(value = "/{productId}/variants", consumes = "multipart/form-data")
    public BaseResponse<ProductVariantResponse> createVariantWithImages(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID productId,
            @Valid @ModelAttribute CreateProductVariantRequest request,
            @RequestParam(value = "images", required = false) List<MultipartFile> images) {
        return BaseResponse.ofCreated(productsService.createVariant(userDetails.getUsername(), productId,
                request, images == null ? List.of() : images));
    }

    @DeleteMapping("/{productId}")
    public BaseResponse<Void> deleteProduct(@AuthenticationPrincipal UserDetails userDetails,
                                            @PathVariable UUID productId) {
        productsService.deleteProduct(userDetails.getUsername(), productId);
        return BaseResponse.ofMessage("Đã xóa sản phẩm");
    }

    @PostMapping("/{productId}/images")
    public BaseResponse<ProductImageResponse> addImage(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID productId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String altText,
            @RequestParam(required = false) Integer sortOrder,
            @RequestParam(defaultValue = "false") boolean primary) {
        return BaseResponse.ofCreated(productsService.addImage(
                userDetails.getUsername(), productId, file, altText, sortOrder, primary));
    }

    @DeleteMapping("/{productId}/images/{imageId}")
    public BaseResponse<Void> deleteImage(@AuthenticationPrincipal UserDetails userDetails,
                                          @PathVariable UUID productId,
                                          @PathVariable UUID imageId) {
        productsService.deleteImage(userDetails.getUsername(), productId, imageId);
        return BaseResponse.ofMessage("Đã xóa ảnh sản phẩm");
    }

}
