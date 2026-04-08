package com.framework.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.exception.BizException;
import com.framework.common.result.ResultCode;
import com.framework.common.oss.OssConfigEntity;
import com.framework.common.oss.OssConfigMapper;
import com.framework.module.system.dto.OssConfigDTO;
import com.framework.module.system.service.SysOssConfigService;
import com.framework.module.system.vo.OssConfigVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysOssConfigServiceImpl implements SysOssConfigService {

    private final OssConfigMapper ossConfigMapper;

    @Override
    public List<OssConfigVO> list() {
        List<OssConfigEntity> entities = ossConfigMapper.selectList(
                new LambdaQueryWrapper<OssConfigEntity>().orderByDesc(OssConfigEntity::getCreateTime));
        return entities.stream().map(this::toVO).toList();
    }

    @Override
    @Transactional
    public void add(OssConfigDTO dto) {
        OssConfigEntity entity = new OssConfigEntity();
        entity.setProvider(dto.getProvider());
        entity.setEndpoint(dto.getEndpoint());
        entity.setRegion(dto.getRegion());
        entity.setAccessKey(dto.getAccessKey());
        entity.setSecretKey(dto.getSecretKey());
        entity.setBucket(dto.getBucket());
        entity.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : 0);
        entity.setRemark(dto.getRemark());
        if (Integer.valueOf(1).equals(entity.getEnabled())) {
            disableAll();
        }
        ossConfigMapper.insert(entity);
    }

    @Override
    @Transactional
    public void update(Long id, OssConfigDTO dto) {
        OssConfigEntity entity = ossConfigMapper.selectById(id);
        if (entity == null) {
            throw new BizException(ResultCode.CONFIG_NOT_FOUND);
        }
        entity.setProvider(dto.getProvider());
        entity.setEndpoint(dto.getEndpoint());
        entity.setRegion(dto.getRegion());
        entity.setAccessKey(dto.getAccessKey());
        entity.setSecretKey(dto.getSecretKey());
        entity.setBucket(dto.getBucket());
        entity.setRemark(dto.getRemark());
        if (dto.getEnabled() != null) {
            if (Integer.valueOf(1).equals(dto.getEnabled())) {
                disableAll();
            }
            entity.setEnabled(dto.getEnabled());
        }
        ossConfigMapper.updateById(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        OssConfigEntity entity = ossConfigMapper.selectById(id);
        if (entity == null) {
            throw new BizException(ResultCode.CONFIG_NOT_FOUND);
        }
        ossConfigMapper.deleteById(id);
    }

    private void disableAll() {
        OssConfigEntity update = new OssConfigEntity();
        update.setEnabled(0);
        ossConfigMapper.update(update,
                new LambdaQueryWrapper<OssConfigEntity>().eq(OssConfigEntity::getEnabled, 1));
    }

    private OssConfigVO toVO(OssConfigEntity entity) {
        OssConfigVO vo = new OssConfigVO();
        vo.setId(entity.getId());
        vo.setProvider(entity.getProvider());
        vo.setEndpoint(entity.getEndpoint());
        vo.setRegion(entity.getRegion());
        vo.setAccessKey(entity.getAccessKey());
        vo.setSecretKey(entity.getSecretKey());
        vo.setBucket(entity.getBucket());
        vo.setEnabled(entity.getEnabled());
        vo.setRemark(entity.getRemark());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
