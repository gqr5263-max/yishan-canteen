package com.yishan.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配送任务（对应 delivery_task 表），与订单一对一
 */
@Data
@TableName("delivery_task")
public class DeliveryTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 外键 -> meal_order.id */
    private Long orderId;

    /** 外键 -> sys_user.id */
    private Long courierId;

    /** WAITING / ACCEPTED / FINISHED */
    private String status;

    private LocalDateTime acceptTime;

    private LocalDateTime finishTime;

    private String remark;
}
