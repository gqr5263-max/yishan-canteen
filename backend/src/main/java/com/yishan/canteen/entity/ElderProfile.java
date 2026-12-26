package com.yishan.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 长者档案（对应 elder_profile 表），一个账号可管理多位长者
 */
@Data
@TableName("elder_profile")
public class ElderProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 归属账号 ID，外键 -> sys_user.id */
    private Long userId;

    private String name;

    /** 1 男 2 女 */
    private Integer gender;

    private String idCard;

    private LocalDate birthDate;

    private String phone;

    private String community;

    private String address;

    /** 普通 / 低盐 / 软食 / 控糖 */
    private String healthTag;

    /** NONE / A类 / B类 */
    private String subsidyType;

    private BigDecimal subsidyBalance;

    private String emergencyContact;

    private String emergencyPhone;

    /** 1 在册 0 已迁出 */
    private Integer status;

    private LocalDateTime createdAt;
}
