package com.framework.module.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.framework.module.system.dto.SysUserPageDTO;
import com.framework.module.system.dto.SysUserUpdateDTO;
import com.framework.module.system.vo.SysUserVO;

import java.util.List;

public interface SysUserService {

    Page<SysUserVO> page(SysUserPageDTO dto);

    SysUserVO detail(Long id);

    void update(Long id, SysUserUpdateDTO dto);

    void delete(Long id);

    void assignRoles(Long id, List<Long> roleIds);

    void resetPwd(Long id);
}
