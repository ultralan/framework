package com.framework.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.framework.common.result.R;
import com.framework.module.system.dto.SysUserPageDTO;
import com.framework.module.system.dto.SysUserUpdateDTO;
import com.framework.module.system.service.SysUserService;
import com.framework.module.system.vo.SysUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @Operation(summary = "分页查询用户")
    @SaCheckPermission("system:user:list")
    @GetMapping("/page")
    public R<Page<SysUserVO>> page(@Valid SysUserPageDTO dto) {
        return R.ok(sysUserService.page(dto));
    }

    @Operation(summary = "用户详情")
    @SaCheckPermission("system:user:list")
    @GetMapping("/{id}")
    public R<SysUserVO> detail(@PathVariable Long id) {
        return R.ok(sysUserService.detail(id));
    }

    @Operation(summary = "修改用户")
    @SaCheckPermission("system:user:edit")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysUserUpdateDTO dto) {
        sysUserService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除用户")
    @SaCheckPermission("system:user:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return R.ok();
    }

    @Operation(summary = "分配角色")
    @SaCheckPermission("system:user:edit")
    @PutMapping("/{id}/roles")
    public R<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(id, roleIds);
        return R.ok();
    }

    @Operation(summary = "重置密码")
    @SaCheckPermission("system:user:edit")
    @PutMapping("/{id}/resetPwd")
    public R<Void> resetPwd(@PathVariable Long id) {
        sysUserService.resetPwd(id);
        return R.ok();
    }
}
