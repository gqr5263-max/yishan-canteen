package com.yishan.canteen.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交评价请求
 */
@Data
public class ReviewDTO {

    @NotNull(message = "请选择要评价的订单")
    private Long orderId;

    @NotNull(message = "请选择评分")
    @Min(value = 1, message = "评分范围为 1-5 分")
    @Max(value = 5, message = "评分范围为 1-5 分")
    private Integer score;

    @Size(max = 500, message = "评价内容不能超过 500 个字符")
    private String content;
}
