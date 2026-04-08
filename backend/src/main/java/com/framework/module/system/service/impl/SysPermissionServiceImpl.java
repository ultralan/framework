package com.framework.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.exception.BizException;
import com.framework.common.result.ResultCode;
import com.framework.module.system.dto.SysPermissionDTO;
import com.framework.module.system.entity.SysPermission;
import com.framework.module.system.entity.SysRolePermission;
import com.framework.module.system.mapper.SysPermissionMapper;
import com.framework.module.system.mapper.SysRolePermissionMapper;
import com.framework.module.system.service.SysPermissionService;
import com.framework.module.system.vo.SysPermissionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl implements SysPermissionService {

    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    @Override
    public List<SysPermissionVO> list() {
        return permissionMapper.selectList(
                        new LambdaQueryWrapper<SysPermission>().orderByAsc(SysPermission::getId))
                .stream().map(this::toVO).toList();
    }

    @Override
    @Transactional
    public void add(SysPermissionDTO dto) {
        Long count = permissionMapper.selectCount(
                new LambdaQueryWrapper<SysPermission>().eq(SysPermission::getPermKey, dto.getPermKey()));
        if (count > 0) {
            throw new BizException(ResultCode.PERMISSION_CODE_EXISTS);
        }
        SysPermission perm = new SysPermission();
        perm.setPermKey(dto.getPermKey());
        perm.setPermName(dto.getPermName());
        permissionMapper.insert(perm);
    }

    @Override
    @Transactional
    public void update(Long id, SysPermissionDTO dto) {
        SysPermission perm = permissionMapper.selectById(id);
        if (perm == null) {
            throw new BizException(ResultCode.PERMISSION_NOT_FOUND);
        }
        Long count = permissionMapper.selectCount(
                new LambdaQueryWrapper<SysPermission>()
                        .eq(SysPermission::getPermKey, dto.getPermKey())
                        .ne(SysPermission::getId, id));
        if (count > 0) {
            throw new BizException(ResultCode.PERMISSION_CODE_EXISTS);
        }
        perm.setPermKey(dto.getPermKey());
        perm.setPermName(dto.getPermName());
        permissionMapper.updateById(perm);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysPermission perm = permissionMapper.selectById(id);
        if (perm == null) {
            throw new BizException(ResultCode.PERMISSION_NOT_FOUND);
        }
        permissionMapper.deleteById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getPermissionId, id));
    }

    private SysPermissionVO toVO(SysPermission perm) {
        SysPermissionVO vo = new SysPermissionVO();
        vo.setId(perm.getId());
        vo.setPermKey(perm.getPermKey());
        vo.setPermName(perm.getPermName());
        vo.setCreateTime(perm.getCreateTime());
        return vo;
    }
}
