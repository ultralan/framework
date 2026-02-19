package com.framework.module.auth.controller;

import com.framework.common.operationlog.OperationLog;
import com.framework.common.result.R;
import com.framework.module.auth.dto.LoginDTO;
import com.framework.module.auth.dto.RefreshTokenDTO;
import com.framework.module.auth.dto.RegisterDTO;
import com.framework.module.auth.service.AuthService;
import com.framework.module.auth.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import static com.framework.common.operationlog.OperationLog.OperationType;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @OperationLog(module = "认证管理", type = OperationType.LOGIN, desc = "用户登录")
    @Operation(summary = "登录")
    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    @OperationLog(module = "认证管理", type = OperationType.CREATE, desc = "用户注册")
    @Operation(summary = "注册")
    @PostMapping("/register")
    public R<Void> register(@RequestBody @Valid RegisterDTO dto) {
        authService.register(dto);
        return R.ok();
    }

    @Operation(summary = "刷新令牌")
    @PostMapping("/refresh")
    public R<LoginVO> refresh(@RequestBody @Valid RefreshTokenDTO dto) {
        return R.ok(authService.refresh(dto));
    }

    @OperationLog(module = "认证管理", type = OperationType.LOGOUT, desc = "用户登出")
    @Operation(summary = "登出")
    @PostMapping("/logout")
    public R<Void> logout() {
        authService.logout();
        return R.ok();
    }

}
