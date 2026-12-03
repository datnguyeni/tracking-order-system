package vn.order_tracking.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.order_tracking.dto.request.CreateProductRequest;
import vn.order_tracking.dto.request.CreateProductVariantRequest;
import vn.order_tracking.dto.request.UpdateProductRequest;
import vn.order_tracking.dto.response.CloudinaryUploadResponse;
import vn.order_tracking.dto.response.ProductImageResponse;
import vn.order_tracking.dto.response.ProductResponse;
import vn.order_tracking.dto.response.ProductVariantResponse;
import vn.order_tracking.entity.Inventories;
import vn.order_tracking.entity.ProductImages;
import vn.order_tracking.entity.Products;
import vn.order_tracking.entity.ProductVariants;
import vn.order_tracking.entity.User;
import vn.order_tracking.exception.AppException;
import vn.order_tracking.exception.ErrorCode;
import vn.order_tracking.mapper.ProductMapper;
import vn.order_tracking.repository.ProductRepository;
import vn.order_tracking.repository.ProductVariantRepository;
import vn.order_tracking.repository.InventoryRepository;
import vn.order_tracking.repository.UserRepository;
import vn.order_tracking.service.Intf.CloudinaryStorageService;
import vn.order_tracking.service.Intf.ProductsService;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductsService {
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;
    private final ProductMapper productMapper;
    private final CloudinaryStorageService cloudinaryStorageService;

    @Override
    @Transactional
    public ProductResponse createProduct(String sellerEmail, CreateProductRequest request) {
        Products product = productMapper.toEntity(request);
        product.setSeller(getSeller(sellerEmail));
        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getMyProducts(String sellerEmail) {
        User seller = getSeller(sellerEmail);
        return productRepository.findAllBySeller_IdAndDeletedFalseOrderByCreatedAtDesc(seller.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProduct(String sellerEmail, UUID productId) {
        return toResponse(getOwnedProduct(sellerEmail, productId));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(String sellerEmail, UUID productId, UpdateProductRequest request) {
        Products product = getOwnedProduct(sellerEmail, productId);
        productMapper.update(request, product);
        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductVariantResponse createVariant(String sellerEmail, UUID productId,
                                               CreateProductVariantRequest request,
                                               List<MultipartFile> imageFiles) {
        Products product = getOwnedProduct(sellerEmail, productId);
        if (productVariantRepository.existsBySku(request.getSku())) {
            throw new AppException(ErrorCode.PRODUCT_VARIANT_SKU_EXISTS);
        }

        ProductVariants variant = new ProductVariants();
        variant.setProduct(product);
        variant.setSku(request.getSku().trim());
        variant.setName(request.getName());
        variant.setColor(request.getColor());
        variant.setSize(request.getSize());
        variant.setPrice(request.getPrice());
        variant.setWeightGrams(request.getWeightGrams());
        variant.setActive(request.isActive());
        variant = productVariantRepository.save(variant);
        UUID variantId = variant.getId();

        Inventories inventory = new Inventories();
        inventory.setProductVariant(variant);
        inventory.setQuantityOnHand(request.getQuantityOnHand() == null ? 0 : request.getQuantityOnHand());
        inventory.setQuantityReserved(0);
        inventoryRepository.save(inventory);

        List<CloudinaryUploadResponse> uploadedImages = new java.util.ArrayList<>();
        try {
            List<MultipartFile> files = imageFiles == null ? List.of() : imageFiles;
            for (int index = 0; index < files.size(); index++) {
                CloudinaryUploadResponse uploaded = cloudinaryStorageService.upload(files.get(index));
                uploadedImages.add(uploaded);

                ProductImages image = new ProductImages();
                image.setProduct(product);
                image.setProductVariant(variant);
                image.setImageUrl(uploaded.getUrl());
                image.setCloudinaryPublicId(uploaded.getPublicId());
                image.setAltText(variant.getName());
                image.setSortOrder(index);
                image.setPrimary(index == 0);
                product.getProductImages().add(image);
            }
            if (!uploadedImages.isEmpty()) {
                productRepository.save(product);
            }
        } catch (RuntimeException exception) {
            uploadedImages.forEach(image -> {
                try {
                    cloudinaryStorageService.delete(image.getPublicId());
                } catch (RuntimeException ignored) {
                    // Preserve the original failure; the uploaded asset can be cleaned up later.
                }
            });
            throw exception;
        }

        ProductVariantResponse response = productMapper.toVariantResponse(variant);
        response.setQuantityOnHand(inventory.getQuantityOnHand());
        response.setQuantityReserved(inventory.getQuantityReserved());
        response.setAvailableQuantity(inventory.getQuantityOnHand());
        response.setImages(product.getProductImages().stream()
                .filter(image -> !image.isDeleted() && image.getProductVariant() != null
                        && image.getProductVariant().getId().equals(variantId))
                .sorted(Comparator.comparing(ProductImages::getSortOrder))
                .map(productMapper::toImageResponse).toList());
        return response;
    }

    @Override
    @Transactional
    public void deleteProduct(String sellerEmail, UUID productId) {
        Products product = getOwnedProduct(sellerEmail, productId);
        for (ProductImages image : product.getProductImages()) {
            if (!image.isDeleted()) {
                cloudinaryStorageService.delete(image.getCloudinaryPublicId());
                image.setDeleted(true);
            }
        }
        product.setDeleted(true);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public ProductImageResponse addImage(String sellerEmail, UUID productId, MultipartFile file,
                                         String altText, Integer sortOrder, boolean primary) {
        Products product = getOwnedProduct(sellerEmail, productId);
        CloudinaryUploadResponse uploaded = cloudinaryStorageService.upload(file);
        try {
            if (primary) {
                product.getProductImages().stream().filter(image -> !image.isDeleted())
                        .forEach(image -> image.setPrimary(false));
            }
            ProductImages image = new ProductImages();
            image.setProduct(product);
            image.setImageUrl(uploaded.getUrl());
            image.setCloudinaryPublicId(uploaded.getPublicId());
            image.setAltText(altText);
            image.setSortOrder(sortOrder == null ? product.getProductImages().size() : sortOrder);
            image.setPrimary(primary || product.getProductImages().stream().noneMatch(i -> !i.isDeleted()));
            product.getProductImages().add(image);
            productRepository.save(product);
            return productMapper.toImageResponse(image);
        } catch (RuntimeException exception) {
            cloudinaryStorageService.delete(uploaded.getPublicId());
            throw exception;
        }
    }

    @Override
    @Transactional
    public void deleteImage(String sellerEmail, UUID productId, UUID imageId) {
        Products product = getOwnedProduct(sellerEmail, productId);
        ProductImages image = product.getProductImages().stream()
                .filter(candidate -> candidate.getId().equals(imageId) && !candidate.isDeleted())
                .findFirst().orElseThrow(() -> new AppException(ErrorCode.PRODUCT_IMAGE_NOT_FOUND));
        cloudinaryStorageService.delete(image.getCloudinaryPublicId());
        image.setDeleted(true);
        if (image.isPrimary()) {
            product.getProductImages().stream().filter(candidate -> !candidate.isDeleted() && candidate != image)
                    .min(Comparator.comparing(ProductImages::getSortOrder))
                    .ifPresent(candidate -> candidate.setPrimary(true));
        }
        productRepository.save(product);
    }

    private User getSeller(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    private Products getOwnedProduct(String sellerEmail, UUID productId) {
        Products product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        if (!product.getSeller().getEmail().equalsIgnoreCase(sellerEmail)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return product;
    }

    private ProductResponse toResponse(Products product) {
        ProductResponse response = productMapper.toResponse(product);
        response.setImages(product.getProductImages().stream()
                .filter(image -> !image.isDeleted() && image.getProductVariant() == null)
                .sorted(Comparator.comparing(ProductImages::getSortOrder))
                .map(productMapper::toImageResponse).toList());
        List<ProductVariants> variants = productVariantRepository
                .findAllByProduct_IdAndDeletedFalseOrderBySkuAsc(product.getId());
        List<UUID> variantIds = variants.stream().map(ProductVariants::getId).toList();
        Map<UUID, Inventories> inventoryByVariantId = new HashMap<>();
        if (!variantIds.isEmpty()) {
            inventoryRepository.findAllByProductVariant_IdInAndDeletedFalse(variantIds)
                    .forEach(inventory -> inventoryByVariantId.put(
                            inventory.getProductVariant().getId(), inventory));
        }
        response.setVariants(variants.stream().map(variant -> {
            ProductVariantResponse variantResponse = productMapper.toVariantResponse(variant);
            Inventories inventory = inventoryByVariantId.get(variant.getId());
            int onHand = inventory == null ? 0 : inventory.getQuantityOnHand();
            int reserved = inventory == null ? 0 : inventory.getQuantityReserved();
            variantResponse.setQuantityOnHand(onHand);
            variantResponse.setQuantityReserved(reserved);
            variantResponse.setAvailableQuantity(Math.max(0, onHand - reserved));
            variantResponse.setImages(product.getProductImages().stream()
                    .filter(image -> !image.isDeleted() && image.getProductVariant() != null
                            && image.getProductVariant().getId().equals(variant.getId()))
                    .sorted(Comparator.comparing(ProductImages::getSortOrder))
                    .map(productMapper::toImageResponse).toList());
            return variantResponse;
        }).toList());
        return response;
    }
}
