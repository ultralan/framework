package com.framework.module.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.cache.CacheService;
import com.framework.common.exception.BizException;
import com.framework.common.result.ResultCode;
import com.framework.module.auth.dto.LoginDTO;
import com.framework.module.auth.dto.RefreshTokenDTO;
import com.framework.module.auth.dto.RegisterDTO;
import com.framework.module.auth.service.AuthService;
import com.framework.module.auth.vo.LoginVO;
import com.framework.module.system.entity.SysRole;
import com.framework.module.system.entity.SysUser;
import com.framework.module.system.entity.SysUserRole;
import com.framework.module.system.mapper.SysRoleMapper;
import com.framework.module.system.mapper.SysUserMapper;
import com.framework.module.system.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String REFRESH_KEY_PREFIX = "auth:refresh:";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final CacheService cacheService;

    @Value("${framework.auth.refresh-token-expire:604800}")
    private long refreshTokenExpire;

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }
        if (user.getStatus() != 1) {
            throw new BizException(ResultCode.ACCOUNT_DISABLED);
        }
        if (StpUtil.isDisable(user.getId())) {
            throw new BizException(ResultCode.ACCOUNT_BANNED);
        }

        StpUtil.login(user.getId());
        return buildLoginVO(user);
    }

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        // 校验用户名唯一
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BizException(ResultCode.USERNAME_EXISTS);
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
    public LoginVO refresh(RefreshTokenDTO dto) {
        String key = REFRESH_KEY_PREFIX + dto.getRefreshToken();
        Long userId = cacheService.get(key, Long.class);
        if (userId == null) {
            throw new BizException(ResultCode.REFRESH_TOKEN_INVALID);
        }
        cacheService.delete(key);

        if (StpUtil.isDisable(userId)) {
            throw new BizException(ResultCode.ACCOUNT_BANNED);
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() != 1) {
            throw new BizException(ResultCode.ACCOUNT_NOT_FOUND_OR_DISABLED);
        }

        StpUtil.login(userId);
        return buildLoginVO(user);
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    private LoginVO buildLoginVO(SysUser user) {
        String refreshToken = IdUtil.simpleUUID();
        cacheService.set(REFRESH_KEY_PREFIX + refreshToken, user.getId(), refreshTokenExpire);

        LoginVO vo = new LoginVO();
        vo.setAccessToken(StpUtil.getTokenValue());
        vo.setRefreshToken(refreshToken);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        return vo;
    }
}
