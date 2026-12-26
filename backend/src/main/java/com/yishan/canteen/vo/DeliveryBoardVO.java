package com.yishan.canteen.vo;

import lombok.Data;

import java.util.List;

/**
 * 配送工作台：待接单池 + 我的配送中任务
 */
@Data
public class DeliveryBoardVO {

    /** 待配送（所有配送员可见，先到先得） */
    private List<OrderVO> available;

    /** 我今日已送达的订单 */
    private List<OrderVO> mine;

    /** 今日已完成送达数 */
    private long finishedToday;
}
