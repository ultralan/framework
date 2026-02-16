package com.framework.module.system.service;

import com.framework.module.system.dto.OssConfigDTO;
import com.framework.module.system.vo.OssConfigVO;

import java.util.List;

public interface SysOssConfigService {

    List<OssConfigVO> list();

    void add(OssConfigDTO dto);

    void update(Long id, OssConfigDTO dto);

    void delete(Long id);
}
