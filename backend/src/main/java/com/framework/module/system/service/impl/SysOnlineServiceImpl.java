package com.framework.module.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.framework.module.system.entity.SysUser;
import com.framework.module.system.mapper.SysUserMapper;
import com.framework.module.system.service.SysOnlineService;
import com.framework.module.system.vo.OnlineUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysOnlineServiceImpl implements SysOnlineService {

    private final SysUserMapper userMapper;

    @Override
    public List<OnlineUserVO> list() {
        List<String> tokens = StpUtil.searchTokenValue("", 0, -1, true);
        List<OnlineUserVO> result = new ArrayList<>();
        for (String token : tokens) {
            Object loginId = StpUtil.getLoginIdByToken(token);
            if (loginId == null) continue;
            Long userId = Long.valueOf(loginId.toString());
            SysUser user = userMapper.selectById(userId);
            if (user == null) continue;
            OnlineUserVO vo = new OnlineUserVO();
            vo.setUserId(userId);
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setTokenValue(token);
            result.add(vo);
        }
        return result;
    }

    @Override
    public void kickout(Long userId) {
        StpUtil.kickout(userId);
    }

    @Override
    public void ban(Long userId, long seconds) {
        StpUtil.disable(userId, seconds);
        StpUtil.kickout(userId);
    }

    @Override
    public void unban(Long userId) {
        StpUtil.untieDisable(userId);
    }
}
