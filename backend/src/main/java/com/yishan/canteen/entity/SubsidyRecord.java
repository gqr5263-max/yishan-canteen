package com.yishan.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 助餐补贴流水（对应 subsidy_record 表），用于对账与审计
 */
@Data
@TableName("subsidy_record")
public class SubsidyRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 外键 -> elder_profile.id */
    private Long elderId;

    /** 外键 -> meal_order.id，充值类流水可为空 */
    private Long orderId;

    /** CONSUME 抵扣 / RECHARGE 充值 */
    private String type;

    private BigDecimal amount;

    private BigDecimal balanceAfter;

    private String remark;

    private LocalDateTime createdAt;
}
