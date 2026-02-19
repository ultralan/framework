package com.framework.module.user.controller;

import com.framework.common.operationlog.OperationLog;
import com.framework.common.result.R;
import com.framework.module.user.service.UserService;
import com.framework.module.user.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "个人中心")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public R<UserInfoVO> info() {
        return R.ok(userService.getUserInfo());
    }

    @OperationLog(module = "个人中心", type = OperationLog.OperationType.UPDATE, desc = "修改头像")
    @Operation(summary = "修改当前用户头像")
    @PutMapping(value = "/avatar", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> updateAvatar(@RequestParam("file") MultipartFile file) {
        return R.ok(userService.updateAvatar(file));
    }
}
