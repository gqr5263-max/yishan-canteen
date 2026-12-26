package com.yishan.canteen.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求
 */
@Data
public class LoginDTO {

    @NotBlank(message = "请输入登录账号")
    @Size(max = 50, message = "账号长度不能超过 50 个字符")
    private String username;

    @NotBlank(message = "请输入登录密码")
    @Size(min = 6, max = 32, message = "密码长度需在 6-32 位之间")
    private String password;
}
