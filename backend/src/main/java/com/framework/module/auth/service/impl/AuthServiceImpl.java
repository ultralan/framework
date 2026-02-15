package com.framework.module.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.exception.BizException;
import com.framework.module.auth.dto.LoginDTO;
import com.framework.module.auth.dto.RegisterDTO;
import com.framework.module.auth.service.AuthService;
import com.framework.module.auth.vo.LoginVO;
import com.framework.module.auth.vo.UserInfoVO;
import com.framework.module.system.entity.*;
import com.framework.module.system.mapper.SysRoleMapper;
import com.framework.module.system.mapper.SysUserMapper;
import com.framework.module.system.mapper.SysUserRoleMapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new BizException("账号已被禁用");
        }

        StpUtil.login(user.getId());

        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        return vo;
    }

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        // 校验用户名唯一
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setStatus(1);
        userMapper.insert(user);

        // 分配默认角色（user）
        SysRole defaultRole = roleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleKey, "user"));
        if (defaultRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(defaultRole.getId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public UserInfoVO getUserInfo() {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 联表查角色: sys_user → sys_user_role → sys_role
        List<String> roleKeys = userMapper.selectJoinList(SysRole.class,
                new MPJLambdaWrapper<SysUser>()
                        .select(SysRole::getRoleKey)
                        .leftJoin(SysUserRole.class, SysUserRole::getUserId, SysUser::getId)
                        .leftJoin(SysRole.class, SysRole::getId, SysUserRole::getRoleId)
                        .eq(SysUser::getId, userId)
        ).stream().map(SysRole::getRoleKey).toList();

        // 联表查权限: sys_user → sys_user_role → sys_role_permission → sys_permission
        List<String> permKeys = userMapper.selectJoinList(SysPermission.class,
                new MPJLambdaWrapper<SysUser>()
                        .distinct()
                        .select(SysPermission::getPermKey)
                        .leftJoin(SysUserRole.class, SysUserRole::getUserId, SysUser::getId)
                        .leftJoin(SysRolePermission.class, SysRolePermission::getRoleId, SysUserRole::getRoleId)
                        .leftJoin(SysPermission.class, SysPermission::getId, SysRolePermission::getPermissionId)
                        .eq(SysUser::getId, userId)
        ).stream().map(SysPermission::getPermKey).toList();

        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(userId);
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRoles(roleKeys);
        vo.setPermissions(permKeys);
        return vo;
    }
}
