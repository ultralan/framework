package com.framework.module.system.service;

import com.framework.module.system.dto.SysPermissionDTO;
import com.framework.module.system.vo.SysPermissionVO;

import java.util.List;

public interface SysPermissionService {

    List<SysPermissionVO> list();

    void add(SysPermissionDTO dto);

    void update(Long id, SysPermissionDTO dto);

    void delete(Long id);
}
