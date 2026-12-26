package com.yishan.canteen.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价视图：长者姓名做脱敏处理，保护个人隐私
 */
@Data
public class ReviewVO {

    private Long id;
    private Long orderId;
    private String orderNo;
    private String elderName;
    private String packageName;
    private Integer score;
    private String content;
    private String reply;
    private LocalDateTime createdAt;
}
