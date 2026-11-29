package vn.order_tracking.service.Intf;

import java.util.List;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;
import vn.order_tracking.dto.request.CreateProductRequest;
import vn.order_tracking.dto.request.CreateProductVariantRequest;
import vn.order_tracking.dto.request.UpdateProductRequest;
import vn.order_tracking.dto.response.ProductImageResponse;
import vn.order_tracking.dto.response.ProductResponse;
import vn.order_tracking.dto.response.ProductVariantResponse;

public interface ProductsService {
    ProductResponse createProduct(String sellerEmail, CreateProductRequest request);
    List<ProductResponse> getMyProducts(String sellerEmail);
    ProductResponse getProduct(String sellerEmail, UUID productId);
    ProductResponse updateProduct(String sellerEmail, UUID productId, UpdateProductRequest request);
    ProductVariantResponse createVariant(String sellerEmail, UUID productId, CreateProductVariantRequest request,
                                         List<MultipartFile> images);
    void deleteProduct(String sellerEmail, UUID productId);
    ProductImageResponse addImage(String sellerEmail, UUID productId, MultipartFile file,
                                  String altText, Integer sortOrder, boolean primary);
    void deleteImage(String sellerEmail, UUID productId, UUID imageId);
}
