package vn.order_tracking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.order_tracking.dto.request.CreateUserRequest;
import vn.order_tracking.dto.request.LoginRequest;
import vn.order_tracking.dto.response.BaseResponse;
import vn.order_tracking.dto.response.UserResponse;
import vn.order_tracking.service.AuthServiceImpl;
import vn.order_tracking.service.Intf.UsersService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthServiceImpl authService;
    private final UsersService usersService;


    @PostMapping("/register")
    public BaseResponse<UserResponse> register(@Valid @RequestBody CreateUserRequest request) {
        return BaseResponse.ofCreated(usersService.createUser(request));
    }


    @PostMapping("/login")
    public BaseResponse<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return BaseResponse.ofSuccess(authService.login(request));
    }
}
