package com.yishan.canteen.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册请求：仅开放长者本人与家属自助注册，员工与配送员由管理员开通
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "请输入登录账号")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]{3,19}$",
            message = "账号需以字母开头，由 4-20 位字母、数字或下划线组成")
    private String username;

    @NotBlank(message = "请输入登录密码")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[\\s\\S]{6,20}$",
            message = "密码需为 6-20 位，且同时包含字母与数字")
    private String password;

    @NotBlank(message = "请输入真实姓名")
    @Size(max = 50, message = "姓名长度不能超过 50 个字符")
    private String realName;

    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "请选择账号类型")
    @Pattern(regexp = "^(ELDER|FAMILY)$", message = "账号类型仅支持长者本人或家属")
    private String role;
}
