package com.yishan.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yishan.canteen.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 饭堂公告 Mapper
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {
}
