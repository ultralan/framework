package com.framework.module.auth.service;

import com.framework.module.auth.dto.LoginDTO;
import com.framework.module.auth.dto.RefreshTokenDTO;
import com.framework.module.auth.dto.RegisterDTO;
import com.framework.module.auth.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void register(RegisterDTO dto);

    void logout();

    LoginVO refresh(RefreshTokenDTO dto);
}
