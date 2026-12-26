package com.yishan.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 助餐预约订单（对应 meal_order 表），系统核心业务表
 */
@Data
@TableName("meal_order")
public class MealOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    /** 外键 -> elder_profile.id */
    private Long elderId;

    /** 外键 -> meal_package.id */
    private Long packageId;

    private LocalDate mealDate;

    private String mealType;

    private Integer quantity;

    /** 下单时的单价快照，防止套餐调价影响历史订单 */
    private BigDecimal unitPrice;

    private BigDecimal subsidyAmount;

    private BigDecimal totalAmount;

    /** DINE_IN 堂食自取 / DELIVERY 送餐上门 */
    private String deliveryType;

    private String address;

    private String pickupCode;

    /** PENDING / ACCEPTED / DELIVERING / COMPLETED / CANCELLED */
    private String status;

    private String remark;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
