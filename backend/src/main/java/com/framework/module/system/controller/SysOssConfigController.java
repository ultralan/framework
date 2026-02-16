package com.framework.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.framework.common.result.R;
import com.framework.module.system.dto.OssConfigDTO;
import com.framework.module.system.service.SysOssConfigService;
import com.framework.module.system.vo.OssConfigVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "OSS 配置管理")
@RestController
@RequestMapping("/system/oss-config")
@RequiredArgsConstructor
public class SysOssConfigController {

    private final SysOssConfigService sysOssConfigService;

    @Operation(summary = "配置列表")
    @SaCheckPermission("system:oss:list")
    @GetMapping("/list")
    public R<List<OssConfigVO>> list() {
        return R.ok(sysOssConfigService.list());
    }

    @Operation(summary = "新增配置")
    @SaCheckPermission("system:oss:edit")
    @PostMapping
    public R<Void> add(@RequestBody @Valid OssConfigDTO dto) {
        sysOssConfigService.add(dto);
        return R.ok();
    }

    @Operation(summary = "修改配置")
    @SaCheckPermission("system:oss:edit")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid OssConfigDTO dto) {
        sysOssConfigService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除配置")
    @SaCheckPermission("system:oss:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        sysOssConfigService.delete(id);
        return R.ok();
    }
}
