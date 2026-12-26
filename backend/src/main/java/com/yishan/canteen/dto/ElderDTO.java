package com.yishan.canteen.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 长者档案新增 / 修改请求
 */
@Data
public class ElderDTO {

    @NotBlank(message = "请输入长者姓名")
    @Size(max = 50, message = "姓名长度不能超过 50 个字符")
    private String name;

    @NotNull(message = "请选择性别")
    @Min(value = 1, message = "性别取值不合法")
    @Max(value = 2, message = "性别取值不合法")
    private Integer gender;

    /** 新增时必填；修改时留空表示沿用原身份证（前端仅能拿到脱敏值） */
    @Pattern(regexp = "^$|^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$",
            message = "身份证号格式不正确")
    private String idCard;

    @NotNull(message = "请选择出生日期")
    @Past(message = "出生日期必须早于今天")
    private LocalDate birthDate;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String phone;

    @NotBlank(message = "请填写所属社区")
    @Size(max = 100, message = "社区名称过长")
    private String community;

    @NotBlank(message = "请填写送餐地址")
    @Size(max = 255, message = "地址过长")
    private String address;

    @Pattern(regexp = "^(普通|低盐|软食|控糖)$", message = "饮食标签不合法")
    private String healthTag;

    @Pattern(regexp = "^(NONE|A类|B类)$", message = "补贴类型不合法")
    private String subsidyType;

    @Size(max = 50, message = "紧急联系人姓名过长")
    private String emergencyContact;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "紧急联系电话格式不正确")
    private String emergencyPhone;
}
