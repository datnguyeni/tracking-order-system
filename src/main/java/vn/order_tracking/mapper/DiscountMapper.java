package vn.order_tracking.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import vn.order_tracking.dto.request.CreateDiscountRequest;
import vn.order_tracking.dto.request.UpdateDiscountRequest;
import vn.order_tracking.dto.response.DiscountResponse;
import vn.order_tracking.entity.Discounts;

@Mapper(componentModel = "spring")
public interface DiscountMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "code", source = "code")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "discountType", source = "discountType")
    @Mapping(target = "discountValue", source = "discountValue")
    @Mapping(target = "maxDiscountAmount", source = "maxDiscountAmount")
    @Mapping(target = "minOrderAmount", source = "minOrderAmount")
    @Mapping(target = "startsAt", source = "startsAt")
    @Mapping(target = "endsAt", source = "endsAt")
    @Mapping(target = "usageLimit", source = "usageLimit")
    @Mapping(target = "perUserLimit", source = "perUserLimit")
    @Mapping(target = "active", source = "active")
    Discounts toEntity(CreateDiscountRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "code", source = "code")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "discountType", source = "discountType")
    @Mapping(target = "discountValue", source = "discountValue")
    @Mapping(target = "maxDiscountAmount", source = "maxDiscountAmount")
    @Mapping(target = "minOrderAmount", source = "minOrderAmount")
    @Mapping(target = "startsAt", source = "startsAt")
    @Mapping(target = "endsAt", source = "endsAt")
    @Mapping(target = "usageLimit", source = "usageLimit")
    @Mapping(target = "perUserLimit", source = "perUserLimit")
    @Mapping(target = "active", source = "active")
    void update(UpdateDiscountRequest request, @MappingTarget Discounts discount);

    @Mapping(target = "active", source = "active")
    DiscountResponse toResponse(Discounts discount);
}
