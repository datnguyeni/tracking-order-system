package vn.order_tracking.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.order_tracking.dto.response.CloudinaryUploadResponse;
import vn.order_tracking.exception.AppException;
import vn.order_tracking.exception.ErrorCode;
import vn.order_tracking.service.Intf.CloudinaryStorageService;

@Service
public class CloudinaryStorageServiceImpl implements CloudinaryStorageService {
    private final Cloudinary cloudinary;

    public CloudinaryStorageServiceImpl(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret) {
        this.cloudinary = cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()
                ? null
                : new Cloudinary(ObjectUtils.asMap(
                        "cloud_name", cloudName,
                        "api_key", apiKey,
                        "api_secret", apiSecret,
                        "secure", true));
    }

    @Override
    public CloudinaryUploadResponse upload(MultipartFile file) {
        if (cloudinary == null) {
            throw new AppException(ErrorCode.CLOUDINARY_NOT_CONFIGURED);
        }
        if (file.isEmpty() || file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "File tải lên phải là ảnh và không được để trống");
        }
        if (file.getSize() > 10L * 1024 * 1024) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Ảnh không được vượt quá 10 MB");
        }

        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", "order-tracking/products",
                    "resource_type", "image"
            ));
            return new CloudinaryUploadResponse((String) result.get("secure_url"),
                    (String) result.get("public_id"));
        } catch (IOException | RuntimeException exception) {
            throw new AppException(ErrorCode.CLOUDINARY_OPERATION_FAILED, "Không thể tải ảnh lên Cloudinary");
        }
    }

    @Override
    public void delete(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        if (cloudinary == null) {
            throw new AppException(ErrorCode.CLOUDINARY_NOT_CONFIGURED);
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException | RuntimeException exception) {
            throw new AppException(ErrorCode.CLOUDINARY_OPERATION_FAILED, "Không thể xóa ảnh khỏi Cloudinary");
        }
    }
}
