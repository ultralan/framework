package com.framework.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.framework.common.exception.BizException;
import com.framework.common.result.ResultCode;
import com.framework.module.system.dto.SysRoleDTO;
import com.framework.module.system.dto.SysRolePageDTO;
import com.framework.module.system.entity.SysPermission;
import com.framework.module.system.entity.SysRole;
import com.framework.module.system.entity.SysRolePermission;
import com.framework.module.system.entity.SysUserRole;
import com.framework.module.system.mapper.SysRoleMapper;
import com.framework.module.system.mapper.SysRolePermissionMapper;
import com.framework.module.system.mapper.SysUserRoleMapper;
import com.framework.module.system.service.SysRoleService;
import com.framework.module.system.vo.SysRoleVO;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    public Page<SysRoleVO> page(SysRolePageDTO dto) {
        Page<SysRole> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(dto.getRoleName()), SysRole::getRoleName, dto.getRoleName())
                .eq(dto.getStatus() != null, SysRole::getStatus, dto.getStatus())
                .orderByDesc(SysRole::getCreateTime);
        Page<SysRole> rolePage = roleMapper.selectPage(page, wrapper);

        Page<SysRoleVO> voPage = new Page<>(rolePage.getCurrent(), rolePage.getSize(), rolePage.getTotal());
        voPage.setRecords(rolePage.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    public List<SysRoleVO> list() {
        List<SysRole> roles = roleMapper.selectList(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getStatus, 1).orderByAsc(SysRole::getId));
        return roles.stream().map(this::toVO).toList();
    }

    @Override
    @Transactional
    public void add(SysRoleDTO dto) {
        Long count = roleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleKey, dto.getRoleKey()));
        if (count > 0) {
            throw new BizException(ResultCode.ROLE_CODE_EXISTS);
        }
        SysRole role = new SysRole();
        role.setRoleKey(dto.getRoleKey());
        role.setRoleName(dto.getRoleName());
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        roleMapper.insert(role);
    }

    @Override
    @Transactional
    public void update(Long id, SysRoleDTO dto) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException(ResultCode.ROLE_NOT_FOUND);
        }
        Long count = roleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleKey, dto.getRoleKey())
                        .ne(SysRole::getId, id));
        if (count > 0) {
            throw new BizException(ResultCode.ROLE_CODE_EXISTS);
        }
        role.setRoleKey(dto.getRoleKey());
        role.setRoleName(dto.getRoleName());
        if (dto.getStatus() != null) {
            role.setStatus(dto.getStatus());
        }
        roleMapper.updateById(role);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException(ResultCode.ROLE_NOT_FOUND);
        }
        roleMapper.deleteById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, id));
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getRoleId, id));
    }

    @Override
    @Transactional
    public void assignPermissions(Long id, List<Long> permissionIds) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException(ResultCode.ROLE_NOT_FOUND);
        }
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, id));
        for (Long permId : permissionIds) {
            SysRolePermission rp = new SysRolePermission();
            rp.setRoleId(id);
            rp.setPermissionId(permId);
            rolePermissionMapper.insert(rp);
        }
    }

    private SysRoleVO toVO(SysRole role) {
        SysRoleVO vo = new SysRoleVO();
        vo.setId(role.getId());
        vo.setRoleKey(role.getRoleKey());
        vo.setRoleName(role.getRoleName());
        vo.setStatus(role.getStatus());
        vo.setCreateTime(role.getCreateTime());

        List<String> permissions = roleMapper.selectJoinList(SysPermission.class,
                        new MPJLambdaWrapper<SysRole>()
                                .selectAll(SysPermission.class)
                                .leftJoin(SysRolePermission.class, SysRolePermission::getRoleId, SysRole::getId)
                                .leftJoin(SysPermission.class, SysPermission::getId, SysRolePermission::getPermissionId)
                                .eq(SysRole::getId, role.getId()))
                .stream().map(SysPermission::getPermName).toList();
        vo.setPermissions(permissions);
        return vo;
    }
}
