package com.yishan.canteen.controller;

import com.yishan.canteen.common.Result;
import com.yishan.canteen.dto.LoginDTO;
import com.yishan.canteen.dto.RegisterDTO;
import com.yishan.canteen.security.UserContext;
import com.yishan.canteen.service.AuthService;
import com.yishan.canteen.vo.LoginVO;
import com.yishan.canteen.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口（1-3）
 */
@Tag(name = "01 认证", description = "登录、注册与当前用户信息")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok("登录成功", authService.login(dto));
    }

    @Operation(summary = "注册（长者本人 / 家属）")
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok("注册成功，请登录", authService.register(dto));
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.ok(authService.getProfile(UserContext.userId()));
    }
}
