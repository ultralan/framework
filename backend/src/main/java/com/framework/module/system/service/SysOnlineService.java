package com.framework.module.system.service;

import com.framework.module.system.vo.OnlineUserVO;

import java.util.List;

public interface SysOnlineService {

    List<OnlineUserVO> list();

    void kickout(Long userId);

    void ban(Long userId, long seconds);

    void unban(Long userId);
}
