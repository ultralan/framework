package com.framework.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.framework.common.result.R;
import com.framework.module.system.dto.SysPermissionDTO;
import com.framework.module.system.service.SysPermissionService;
import com.framework.module.system.vo.SysPermissionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "权限管理")
@RestController
@RequestMapping("/system/permission")
@RequiredArgsConstructor
public class SysPermissionController {

    private final SysPermissionService sysPermissionService;

    @Operation(summary = "全量权限列表")
    @SaCheckPermission("system:permission:list")
    @GetMapping("/list")
    public R<List<SysPermissionVO>> list() {
        return R.ok(sysPermissionService.list());
    }

    @Operation(summary = "新增权限")
    @SaCheckPermission("system:permission:edit")
    @PostMapping
    public R<Void> add(@RequestBody @Valid SysPermissionDTO dto) {
        sysPermissionService.add(dto);
        return R.ok();
    }

    @Operation(summary = "修改权限")
    @SaCheckPermission("system:permission:edit")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid SysPermissionDTO dto) {
        sysPermissionService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除权限")
    @SaCheckPermission("system:permission:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        sysPermissionService.delete(id);
        return R.ok();
    }
}
