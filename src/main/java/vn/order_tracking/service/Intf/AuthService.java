package vn.order_tracking.service.Intf;

import vn.order_tracking.dto.request.LoginRequest;
import vn.order_tracking.dto.response.UserResponse;

public interface AuthService {

    UserResponse login(LoginRequest request);

}
