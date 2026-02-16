package com.framework.module.system.service;

import com.framework.module.system.dto.LlmConfigDTO;
import com.framework.module.system.vo.LlmConfigVO;

import java.util.List;

public interface SysLlmConfigService {

    List<LlmConfigVO> list();

    void add(LlmConfigDTO dto);

    void update(Long id, LlmConfigDTO dto);

    void delete(Long id);
}
