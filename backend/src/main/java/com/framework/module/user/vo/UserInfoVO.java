package com.framework.module.user.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoVO {

    private Long userId;

    private String username;

    private String nickname;

    private String avatar;

    private List<String> roles;

    private List<String> permissions;
}
