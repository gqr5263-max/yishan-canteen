package com.yishan.canteen.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 预约下单请求
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "请选择就餐长者")
    private Long elderId;

    @NotNull(message = "请选择助餐套餐")
    private Long packageId;

    @NotNull(message = "请选择用餐日期")
    @FutureOrPresent(message = "只能预约今天及以后的用餐日期")
    private LocalDate mealDate;

    @NotNull(message = "请填写份数")
    @Min(value = 1, message = "份数至少为 1")
    @Max(value = 10, message = "单次预约份数不能超过 10 份")
    private Integer quantity;

    @NotBlank(message = "请选择取餐方式")
    @Pattern(regexp = "^(DINE_IN|DELIVERY)$", message = "取餐方式不合法")
    private String deliveryType;

    @Size(max = 255, message = "备注过长")
    private String remark;
}
