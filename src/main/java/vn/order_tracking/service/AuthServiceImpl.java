package vn.order_tracking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import vn.order_tracking.dto.request.LoginRequest;
import vn.order_tracking.dto.response.UserResponse;
import vn.order_tracking.exception.AppException;
import vn.order_tracking.exception.ErrorCode;
import vn.order_tracking.service.Intf.AuthService;
import vn.order_tracking.service.Intf.UsersService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UsersService usersService;

    @Override
    public UserResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    request.getEmail(), request.getPassword()));
        } catch (AuthenticationException exception) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        return usersService.getUserByEmail(request.getEmail());
    }
}
