package com.yishan.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 助餐套餐（对应 meal_package 表）
 */
@Data
@TableName("meal_package")
public class MealPackage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    /** BREAKFAST / LUNCH / DINNER */
    private String mealType;

    private BigDecimal price;

    private String imageUrl;

    private String description;

    private Integer calories;

    /** 适宜人群：普通 / 低盐 / 软食 / 控糖 */
    private String suitTag;

    /** 每日可供应份数 */
    private Integer stock;

    /** 1 上架 0 下架 */
    private Integer status;

    private LocalDateTime createdAt;
}
