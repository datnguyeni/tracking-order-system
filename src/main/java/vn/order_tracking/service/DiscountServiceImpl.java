package vn.order_tracking.service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.order_tracking.dto.request.CreateDiscountRequest;
import vn.order_tracking.dto.request.UpdateDiscountRequest;
import vn.order_tracking.dto.response.DiscountResponse;
import vn.order_tracking.entity.Discounts;
import vn.order_tracking.entity.enums.DiscountType;
import vn.order_tracking.exception.AppException;
import vn.order_tracking.exception.ErrorCode;
import vn.order_tracking.mapper.DiscountMapper;
import vn.order_tracking.repository.DiscountRepository;
import vn.order_tracking.service.Intf.DiscountsService;

@Service
@RequiredArgsConstructor
public class DiscountServiceImpl implements DiscountsService {
    private final DiscountRepository discountRepository;
    private final DiscountMapper discountMapper;

    @Override
    @Transactional
    public DiscountResponse create(CreateDiscountRequest request) {
        String code = normalizeCode(request.getCode());
        if (discountRepository.existsByCodeIgnoreCase(code)) {
            throw new AppException(ErrorCode.DISCOUNT_CODE_EXISTS);
        }
        validateBusinessRules(request.getDiscountType(), request.getDiscountValue(),
                request.getStartsAt(), request.getEndsAt());

        Discounts discount = discountMapper.toEntity(request);
        discount.setCode(code);
        return discountMapper.toResponse(discountRepository.save(discount));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiscountResponse> getAll() {
        return discountRepository.findAllByDeletedFalseOrderByCreatedAtDesc().stream()
                .map(discountMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DiscountResponse getById(UUID id) {
        return discountMapper.toResponse(getDiscount(id));
    }

    @Override
    @Transactional
    public DiscountResponse update(UUID id, UpdateDiscountRequest request) {
        Discounts discount = getDiscount(id);
        String code = normalizeCode(request.getCode());
        if (discountRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new AppException(ErrorCode.DISCOUNT_CODE_EXISTS);
        }
        validateBusinessRules(request.getDiscountType(), request.getDiscountValue(),
                request.getStartsAt(), request.getEndsAt());

        discountMapper.update(request, discount);
        discount.setCode(code);
        return discountMapper.toResponse(discountRepository.save(discount));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Discounts discount = getDiscount(id);
        discount.setDeleted(true);
        discount.setActive(false);
        discountRepository.save(discount);
    }

    private Discounts getDiscount(UUID id) {
        return discountRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.DISCOUNT_NOT_FOUND));
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private void validateBusinessRules(DiscountType type, java.math.BigDecimal value,
                                       java.time.Instant startsAt, java.time.Instant endsAt) {
        if (!endsAt.isAfter(startsAt)) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "endsAt must be later than startsAt");
        }
        if (type == DiscountType.PERCENT && value.compareTo(java.math.BigDecimal.valueOf(100)) > 0) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "PERCENT discountValue cannot exceed 100");
        }
    }
}
