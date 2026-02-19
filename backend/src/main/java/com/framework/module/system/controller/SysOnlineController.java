package com.framework.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.framework.common.result.R;
import com.framework.module.system.service.SysOnlineService;
import com.framework.module.system.vo.OnlineUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "在线用户管理")
@RestController
@RequestMapping("/system/online")
@RequiredArgsConstructor
public class SysOnlineController {

    private final SysOnlineService sysOnlineService;

    @SaCheckPermission("system:online:list")
    @Operation(summary = "在线用户列表")
    @GetMapping("/list")
    public R<List<OnlineUserVO>> list() {
        return R.ok(sysOnlineService.list());
    }

    @SaCheckPermission("system:online:kickout")
    @Operation(summary = "踢人下线")
    @PostMapping("/kickout/{userId}")
    public R<Void> kickout(@PathVariable Long userId) {
        sysOnlineService.kickout(userId);
        return R.ok();
    }

    @SaCheckPermission("system:online:ban")
    @Operation(summary = "封禁用户")
    @PostMapping("/ban/{userId}")
    public R<Void> ban(@PathVariable Long userId, @RequestParam(defaultValue = "86400") long seconds) {
        sysOnlineService.ban(userId, seconds);
        return R.ok();
    }

    @SaCheckPermission("system:online:ban")
    @Operation(summary = "解封用户")
    @PostMapping("/unban/{userId}")
    public R<Void> unban(@PathVariable Long userId) {
        sysOnlineService.unban(userId);
        return R.ok();
    }
}
