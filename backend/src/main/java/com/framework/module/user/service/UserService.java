package com.framework.module.user.service;

import com.framework.module.user.vo.UserInfoVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    UserInfoVO getUserInfo();

    String updateAvatar(MultipartFile file);
}
