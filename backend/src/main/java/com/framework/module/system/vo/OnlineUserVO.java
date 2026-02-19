package com.framework.module.system.vo;

import lombok.Data;

@Data
public class OnlineUserVO {

    private Long userId;

    private String username;

    private String nickname;

    private String tokenValue;
}
