package com.pethospital.controller;

import com.pethospital.common.Result;
import com.pethospital.dto.LoginRequest;
import com.pethospital.dto.LoginResponse;
import com.pethospital.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("登录失败：" + e.getMessage());
        }
    }
}
