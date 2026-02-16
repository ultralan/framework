package com.framework.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.framework.common.result.R;
import com.framework.module.system.dto.LlmConfigDTO;
import com.framework.module.system.service.SysLlmConfigService;
import com.framework.module.system.vo.LlmConfigVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "LLM 配置管理")
@RestController
@RequestMapping("/system/llm-config")
@RequiredArgsConstructor
public class SysLlmConfigController {

    private final SysLlmConfigService sysLlmConfigService;

    @Operation(summary = "配置列表")
    @SaCheckPermission("system:llm:list")
    @GetMapping("/list")
    public R<List<LlmConfigVO>> list() {
        return R.ok(sysLlmConfigService.list());
    }

    @Operation(summary = "新增配置")
    @SaCheckPermission("system:llm:edit")
    @PostMapping
    public R<Void> add(@RequestBody @Valid LlmConfigDTO dto) {
        sysLlmConfigService.add(dto);
        return R.ok();
    }

    @Operation(summary = "修改配置")
    @SaCheckPermission("system:llm:edit")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid LlmConfigDTO dto) {
        sysLlmConfigService.update(id, dto);
        return R.ok();
    }

    @Operation(summary = "删除配置")
    @SaCheckPermission("system:llm:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        sysLlmConfigService.delete(id);
        return R.ok();
    }
}
