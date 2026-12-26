package com.yishan.canteen.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 饭堂公告（对应 notice 表）
 */
@Data
@TableName("notice")
public class Notice {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    /** 外键 -> sys_user.id */
    private Long publisherId;

    /** 1 发布 0 下线 */
    private Integer status;

    private LocalDateTime createdAt;
}
