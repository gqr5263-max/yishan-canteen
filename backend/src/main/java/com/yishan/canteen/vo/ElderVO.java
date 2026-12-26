package com.yishan.canteen.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 长者档案视图：身份证号脱敏后返回，避免敏感信息外泄
 */
@Data
public class ElderVO {

    private Long id;
    private Long userId;
    private String name;
    private Integer gender;
    private String genderName;
    private Integer age;
    /** 脱敏身份证，如 1101**********7721 */
    private String idCardMasked;
    private LocalDate birthDate;
    private String phone;
    private String community;
    private String address;
    private String healthTag;
    private String subsidyType;
    private BigDecimal subsidyBalance;
    private String emergencyContact;
    private String emergencyPhone;
    private Integer status;
    private LocalDateTime createdAt;
}
