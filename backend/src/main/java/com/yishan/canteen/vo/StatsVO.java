package com.yishan.canteen.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 运营看板数据
 */
@Data
public class StatsVO {

    /** 在册长者数 */
    private long elderCount;
    /** 上架套餐数 */
    private long packageCount;
    /** 今日订单数 */
    private long todayOrderCount;
    /** 今日助餐份数 */
    private long todayPortions;
    /** 今日实收金额 */
    private BigDecimal todayAmount;
    /** 待接单订单数 */
    private long pendingCount;
    /** 配送中订单数 */
    private long deliveringCount;
    /** 平均评分 */
    private BigDecimal avgScore;
    /** 本月补贴支出合计 */
    private BigDecimal monthSubsidy;
    /** 近 7 日订单趋势 */
    private List<DailyStat> last7Days;
    /** 套餐销量排行（前 5） */
    private List<PackageRank> topPackages;
    /** 最新公告（前 3 条） */
    private List<NoticeVO> notices;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyStat {
        private String date;
        private String label;
        private long count;
        private BigDecimal amount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PackageRank {
        private Long packageId;
        private String name;
        private long count;
    }
}
