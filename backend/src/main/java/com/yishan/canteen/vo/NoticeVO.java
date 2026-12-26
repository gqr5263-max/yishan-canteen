package com.yishan.canteen.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告视图
 */
@Data
public class NoticeVO {

    private Long id;
    private String title;
    private String content;
    private String publisherName;
    private LocalDateTime createdAt;
}
