package com.yishan.canteen.vo;

import lombok.Data;

/**
 * 用户信息视图（不含密码等敏感字段）
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String role;
    private String roleName;
    private String avatar;
    private Integer status;
}
