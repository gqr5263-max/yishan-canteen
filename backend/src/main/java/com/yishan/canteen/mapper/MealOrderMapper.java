package com.yishan.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yishan.canteen.entity.MealOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 助餐订单 Mapper
 */
@Mapper
public interface MealOrderMapper extends BaseMapper<MealOrder> {
}
