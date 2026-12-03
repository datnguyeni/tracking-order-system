package vn.order_tracking.service.Intf;

import org.springframework.web.multipart.MultipartFile;
import vn.order_tracking.dto.response.CloudinaryUploadResponse;

public interface CloudinaryStorageService {
    CloudinaryUploadResponse upload(MultipartFile file);
    void delete(String publicId);
}
