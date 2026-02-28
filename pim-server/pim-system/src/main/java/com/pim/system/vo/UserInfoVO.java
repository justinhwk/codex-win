package com.pim.system.vo;

import lombok.Data;

@Data
public class UserInfoVO {
    private Long id;
    private String username;
    private String realName;
    private String avatar;
    private Long deptId;
}
