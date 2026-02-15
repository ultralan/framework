package com.framework.module.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.framework.module.system.dto.SysRoleDTO;
import com.framework.module.system.dto.SysRolePageDTO;
import com.framework.module.system.vo.SysRoleVO;

import java.util.List;

public interface SysRoleService {

    Page<SysRoleVO> page(SysRolePageDTO dto);

    List<SysRoleVO> list();

    void add(SysRoleDTO dto);

    void update(Long id, SysRoleDTO dto);

    void delete(Long id);

    void assignPermissions(Long id, List<Long> permissionIds);
}
