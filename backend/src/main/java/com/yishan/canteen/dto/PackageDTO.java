package com.yishan.canteen.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 助餐套餐新增请求
 */
@Data
public class PackageDTO {

    @NotBlank(message = "请输入套餐名称")
    @Size(max = 80, message = "套餐名称不能超过 80 个字符")
    private String name;

    @NotBlank(message = "请选择餐次")
    @Pattern(regexp = "^(BREAKFAST|LUNCH|DINNER)$", message = "餐次不合法")
    private String mealType;

    @NotNull(message = "请输入套餐价格")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    @DecimalMax(value = "999.99", message = "价格超出允许范围")
    private BigDecimal price;

    @Size(max = 255, message = "图片地址过长")
    private String imageUrl;

    @Size(max = 255, message = "套餐说明过长")
    private String description;

    @Min(value = 0, message = "热量不能为负数")
    @Max(value = 5000, message = "热量超出合理范围")
    private Integer calories;

    @Pattern(regexp = "^(普通|低盐|软食|控糖)$", message = "适宜人群标签不合法")
    private String suitTag;

    @NotNull(message = "请输入每日供应份数")
    @Min(value = 0, message = "供应份数不能为负数")
    @Max(value = 9999, message = "供应份数超出合理范围")
    private Integer stock;
}
