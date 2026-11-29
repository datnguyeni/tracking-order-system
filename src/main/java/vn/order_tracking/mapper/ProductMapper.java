package vn.order_tracking.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import vn.order_tracking.dto.request.CreateProductRequest;
import vn.order_tracking.dto.request.UpdateProductRequest;
import vn.order_tracking.dto.response.ProductImageResponse;
import vn.order_tracking.dto.response.ProductResponse;
import vn.order_tracking.dto.response.ProductVariantResponse;
import vn.order_tracking.entity.ProductImages;
import vn.order_tracking.entity.ProductVariants;
import vn.order_tracking.entity.Products;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "status", source = "status")
    Products toEntity(CreateProductRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "status", source = "status")
    void update(UpdateProductRequest request, @MappingTarget Products product);

    @Mapping(target = "sellerId", source = "seller.id")
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "variants", ignore = true)
    ProductResponse toResponse(Products product);

    ProductImageResponse toImageResponse(ProductImages image);

    @Mapping(target = "active", source = "active")
    @Mapping(target = "quantityOnHand", ignore = true)
    @Mapping(target = "quantityReserved", ignore = true)
    @Mapping(target = "availableQuantity", ignore = true)
    @Mapping(target = "images", ignore = true)
    ProductVariantResponse toVariantResponse(ProductVariants variant);
}
