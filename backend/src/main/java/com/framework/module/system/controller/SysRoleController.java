package com.framework.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.framework.common.result.R;
import com.framework.module.system.dto.SysRoleDTO;
import com.framework.module.system.dto.SysRolePageDTO;
import com.framework.module.system.service.SysRoleService;
import com.framework.module.system.vo.SysRoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @Operation(summary = "分页查询角色")
    @SaCheckPermission("system:role:list")
    @GetMapping("/page")
    public R<Page<SysRoleVO>> page(@Valid SysRolePageDTO dto) {
        return R.ok(sysRoleService.page(dto));
    }

    @Operation(summary = "全量角色列表")
    @SaCheckPermission("system:role:list")
    @GetMapping("/list")
    public R<List<SysRoleVO>> list() {
        return R.ok(sysRoleService.list());
    }

    @Operation(summary = "新增角色")
    @SaCheckPermission("system:role:edit")
    @PostMapping
    public R<Void> add(@RequestBody @Valid SysRoleDTO dto) {
        sysRoleService.add(dto);
        return R.ok();
    }

    @Operation(summary = "修改角色")
    @SaCheckPermission("system:role:edit")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid SysRoleDTO dto) {
        sysRoleService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除角色")
    @SaCheckPermission("system:role:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return R.ok();
    }

    @Operation(summary = "分配权限")
    @SaCheckPermission("system:role:edit")
    @PutMapping("/{id}/permissions")
    public R<Void> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        sysRoleService.assignPermissions(id, permissionIds);
        return R.ok();
    }
}
