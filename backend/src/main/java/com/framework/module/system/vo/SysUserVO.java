package com.framework.module.system.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SysUserVO {

    private Long id;

    private String username;

    private String nickname;

    private String avatar;

    private Integer status;

    private LocalDateTime createTime;

    private List<String> roles;
}
