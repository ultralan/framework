package com.framework.module.auth.service;

import com.framework.module.auth.dto.LoginDTO;
import com.framework.module.auth.dto.RegisterDTO;
import com.framework.module.auth.vo.LoginVO;
import com.framework.module.auth.vo.UserInfoVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void register(RegisterDTO dto);

    void logout();

    UserInfoVO getUserInfo();
}
