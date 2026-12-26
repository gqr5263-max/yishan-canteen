package com.yishan.canteen.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 订单视图：聚合长者、套餐、配送员等关联信息，减少前端多次请求
 */
@Data
public class OrderVO {

    private Long id;
    private String orderNo;

    private Long elderId;
    private String elderName;
    private String elderCommunity;

    private Long packageId;
    private String packageName;
    private String packageImage;
    private String packageSuitTag;

    private LocalDate mealDate;
    private String mealType;
    private String mealTypeName;

    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subsidyAmount;
    private BigDecimal totalAmount;

    private String deliveryType;
    private String deliveryTypeName;
    private String address;
    private String pickupCode;

    private String status;
    private String statusName;
    private String remark;

    /** 配送员姓名，仅配送单有值 */
    private String courierName;

    /** 当前用户是否可对这笔订单发起评价 */
    private boolean reviewable;

    private LocalDateTime createdAt;
}
