package com.yishan.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 助餐服务评价（对应 review 表），一单一评
 */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 外键 -> meal_order.id */
    private Long orderId;

    /** 外键 -> elder_profile.id */
    private Long elderId;

    /** 1-5 分 */
    private Integer score;

    private String content;

    /** 饭堂回复 */
    private String reply;

    /** 1 展示 0 隐藏 */
    private Integer status;

    private LocalDateTime createdAt;
}
