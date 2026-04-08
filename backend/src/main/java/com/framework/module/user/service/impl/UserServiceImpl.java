package com.framework.module.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.io.FileUtil;
import com.framework.common.exception.BizException;
import com.framework.common.result.ResultCode;
import com.framework.common.oss.OssService;
import com.framework.module.system.entity.*;
import com.framework.module.system.mapper.SysUserMapper;
import com.framework.module.user.service.UserService;
import com.framework.module.user.vo.UserInfoVO;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final OssService ossService;

    @Override
    public UserInfoVO getUserInfo() {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }

        List<String> roleKeys = userMapper.selectJoinList(SysRole.class,
                new MPJLambdaWrapper<SysUser>()
                        .select(SysRole::getRoleKey)
                        .leftJoin(SysUserRole.class, SysUserRole::getUserId, SysUser::getId)
                        .leftJoin(SysRole.class, SysRole::getId, SysUserRole::getRoleId)
                        .eq(SysUser::getId, userId)
        ).stream().map(SysRole::getRoleKey).toList();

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
        vo.setAvatar(user.getAvatar());
        vo.setRoles(roleKeys);
        vo.setPermissions(permKeys);
        return vo;
    }

    @Override
    public String updateAvatar(MultipartFile file) {
        long userId = StpUtil.getLoginIdAsLong();
        String ext = FileUtil.extName(file.getOriginalFilename());
        String key = "avatar/" + userId + "." + ext;
        try {
            String url = ossService.upload(key, file.getInputStream(), file.getContentType());
            SysUser user = new SysUser();
            user.setId(userId);
            user.setAvatar(url);
            userMapper.updateById(user);
            return url;
        } catch (IOException e) {
            throw new BizException(ResultCode.AVATAR_UPLOAD_FAILED);
        }
    }
}
