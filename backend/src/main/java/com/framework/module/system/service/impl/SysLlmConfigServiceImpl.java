package com.framework.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.exception.BizException;
import com.framework.common.result.ResultCode;
import com.framework.common.llm.LlmConfigEntity;
import com.framework.common.llm.LlmConfigMapper;
import com.framework.module.system.dto.LlmConfigDTO;
import com.framework.module.system.service.SysLlmConfigService;
import com.framework.module.system.vo.LlmConfigVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysLlmConfigServiceImpl implements SysLlmConfigService {

    private final LlmConfigMapper llmConfigMapper;

    @Override
    public List<LlmConfigVO> list() {
        List<LlmConfigEntity> entities = llmConfigMapper.selectList(
                new LambdaQueryWrapper<LlmConfigEntity>().orderByDesc(LlmConfigEntity::getCreateTime));
        return entities.stream().map(this::toVO).toList();
    }

    @Override
    @Transactional
    public void add(LlmConfigDTO dto) {
        LlmConfigEntity entity = new LlmConfigEntity();
        entity.setProvider(dto.getProvider());
        entity.setApiUrl(dto.getApiUrl());
        entity.setApiKey(dto.getApiKey());
        entity.setModel(dto.getModel());
        entity.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : 0);
        entity.setRemark(dto.getRemark());
        if (Integer.valueOf(1).equals(entity.getEnabled())) {
            disableAll();
        }
        llmConfigMapper.insert(entity);
    }

    @Override
    @Transactional
    public void update(Long id, LlmConfigDTO dto) {
        LlmConfigEntity entity = llmConfigMapper.selectById(id);
        if (entity == null) {
            throw new BizException(ResultCode.CONFIG_NOT_FOUND);
        }
        entity.setProvider(dto.getProvider());
        entity.setApiUrl(dto.getApiUrl());
        entity.setApiKey(dto.getApiKey());
        entity.setModel(dto.getModel());
        entity.setRemark(dto.getRemark());
        if (dto.getEnabled() != null) {
            if (Integer.valueOf(1).equals(dto.getEnabled())) {
                disableAll();
            }
            entity.setEnabled(dto.getEnabled());
        }
        llmConfigMapper.updateById(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LlmConfigEntity entity = llmConfigMapper.selectById(id);
        if (entity == null) {
            throw new BizException(ResultCode.CONFIG_NOT_FOUND);
        }
        llmConfigMapper.deleteById(id);
    }

    /** 启用新配置前，先把其他全部禁用 */
    private void disableAll() {
        LlmConfigEntity update = new LlmConfigEntity();
        update.setEnabled(0);
        llmConfigMapper.update(update,
                new LambdaQueryWrapper<LlmConfigEntity>().eq(LlmConfigEntity::getEnabled, 1));
    }

    private LlmConfigVO toVO(LlmConfigEntity entity) {
        LlmConfigVO vo = new LlmConfigVO();
        vo.setId(entity.getId());
        vo.setProvider(entity.getProvider());
        vo.setApiUrl(entity.getApiUrl());
        vo.setApiKey(entity.getApiKey());
        vo.setModel(entity.getModel());
        vo.setEnabled(entity.getEnabled());
        vo.setRemark(entity.getRemark());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
