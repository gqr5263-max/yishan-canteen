package com.yishan.canteen.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yishan.canteen.entity.DeliveryTask;
import com.yishan.canteen.entity.ElderProfile;
import com.yishan.canteen.entity.MealOrder;
import com.yishan.canteen.entity.MealPackage;
import com.yishan.canteen.entity.Notice;
import com.yishan.canteen.entity.Review;
import com.yishan.canteen.entity.SubsidyRecord;
import com.yishan.canteen.entity.SysUser;
import com.yishan.canteen.mapper.DeliveryTaskMapper;
import com.yishan.canteen.mapper.ElderProfileMapper;
import com.yishan.canteen.mapper.MealOrderMapper;
import com.yishan.canteen.mapper.MealPackageMapper;
import com.yishan.canteen.mapper.NoticeMapper;
import com.yishan.canteen.mapper.ReviewMapper;
import com.yishan.canteen.mapper.SubsidyRecordMapper;
import com.yishan.canteen.mapper.SysUserMapper;
import com.yishan.canteen.vo.NoticeVO;
import com.yishan.canteen.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 运营看板统计服务
 * 说明：统计口径统一在 Java 侧聚合，避免不同数据库方言导致的 SQL 兼容问题。
 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final MealOrderMapper orderMapper;
    private final ElderProfileMapper elderMapper;
    private final MealPackageMapper packageMapper;
    private final ReviewMapper reviewMapper;
    private final SubsidyRecordMapper subsidyMapper;
    private final DeliveryTaskMapper taskMapper;
    private final NoticeMapper noticeMapper;
    private final SysUserMapper userMapper;

    public StatsVO overview() {
        LocalDate today = LocalDate.now();
        StatsVO vo = new StatsVO();

        vo.setElderCount(nullSafe(elderMapper.selectCount(
                Wrappers.<ElderProfile>lambdaQuery().eq(ElderProfile::getStatus, 1))));
        vo.setPackageCount(nullSafe(packageMapper.selectCount(
                Wrappers.<MealPackage>lambdaQuery().eq(MealPackage::getStatus, 1))));

        // 今日订单（排除已取消）
        List<MealOrder> todayOrders = orderMapper.selectList(Wrappers.<MealOrder>lambdaQuery()
                .eq(MealOrder::getMealDate, today)
                .ne(MealOrder::getStatus, "CANCELLED"));
        vo.setTodayOrderCount(todayOrders.size());
        vo.setTodayPortions(todayOrders.stream().mapToLong(o -> o.getQuantity() == null ? 0 : o.getQuantity()).sum());
        vo.setTodayAmount(todayOrders.stream()
                .map(o -> o.getTotalAmount() == null ? BigDecimal.ZERO : o.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        vo.setPendingCount(nullSafe(orderMapper.selectCount(Wrappers.<MealOrder>lambdaQuery()
                .eq(MealOrder::getStatus, "PENDING"))));
        vo.setDeliveringCount(nullSafe(taskMapper.selectCount(Wrappers.<DeliveryTask>lambdaQuery()
                .eq(DeliveryTask::getStatus, "ACCEPTED"))));

        // 平均评分
        List<Review> reviews = reviewMapper.selectList(Wrappers.<Review>lambdaQuery()
                .select(Review::getScore));
        if (reviews.isEmpty()) {
            vo.setAvgScore(BigDecimal.ZERO);
        } else {
            double avg = reviews.stream().mapToInt(Review::getScore).average().orElse(0);
            vo.setAvgScore(BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP));
        }

        // 本月补贴支出
        LocalDate monthStart = today.withDayOfMonth(1);
        BigDecimal monthSubsidy = subsidyMapper.selectList(Wrappers.<SubsidyRecord>lambdaQuery()
                        .eq(SubsidyRecord::getType, "CONSUME")
                        .ge(SubsidyRecord::getCreatedAt, monthStart.atStartOfDay()))
                .stream().map(SubsidyRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setMonthSubsidy(monthSubsidy.setScale(2, RoundingMode.HALF_UP));

        vo.setLast7Days(buildTrend(today));
        vo.setTopPackages(buildTopPackages());
        vo.setNotices(buildNotices());
        return vo;
    }

    /** 近 7 日订单趋势（含订单数与实收金额） */
    private List<StatsVO.DailyStat> buildTrend(LocalDate today) {
        LocalDate start = today.minusDays(6);
        List<MealOrder> orders = orderMapper.selectList(Wrappers.<MealOrder>lambdaQuery()
                .ge(MealOrder::getMealDate, start)
                .le(MealOrder::getMealDate, today)
                .ne(MealOrder::getStatus, "CANCELLED"));

        Map<LocalDate, List<MealOrder>> grouped = orders.stream()
                .collect(Collectors.groupingBy(MealOrder::getMealDate));

        List<StatsVO.DailyStat> list = new ArrayList<>(7);
        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("M月d日");
        for (int i = 0; i < 7; i++) {
            LocalDate date = start.plusDays(i);
            List<MealOrder> dayOrders = grouped.getOrDefault(date, List.of());
            BigDecimal amount = dayOrders.stream()
                    .map(o -> o.getTotalAmount() == null ? BigDecimal.ZERO : o.getTotalAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            list.add(new StatsVO.DailyStat(date.toString(), date.format(labelFmt), dayOrders.size(),
                    amount.setScale(2, RoundingMode.HALF_UP)));
        }
        return list;
    }

    /** 套餐销量前 5 */
    private List<StatsVO.PackageRank> buildTopPackages() {
        List<MealOrder> orders = orderMapper.selectList(Wrappers.<MealOrder>lambdaQuery()
                .select(MealOrder::getPackageId, MealOrder::getQuantity)
                .ne(MealOrder::getStatus, "CANCELLED"));
        Map<Long, Long> counter = orders.stream().collect(Collectors.groupingBy(
                MealOrder::getPackageId,
                Collectors.summingLong(o -> o.getQuantity() == null ? 0 : o.getQuantity())));

        List<MealPackage> packages = counter.isEmpty() ? List.of()
                : packageMapper.selectBatchIds(counter.keySet());
        Map<Long, MealPackage> packageMap = packages.stream()
                .collect(Collectors.toMap(MealPackage::getId, Function.identity()));

        return counter.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    MealPackage pkg = packageMap.get(e.getKey());
                    return new StatsVO.PackageRank(e.getKey(),
                            pkg == null ? "已下架套餐" : pkg.getName(), e.getValue());
                })
                .collect(Collectors.toList());
    }

    /** 最新 3 条公告 */
    private List<NoticeVO> buildNotices() {
        List<Notice> notices = noticeMapper.selectList(Wrappers.<Notice>lambdaQuery()
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getId)
                .last("limit 3"));
        if (notices.isEmpty()) {
            return List.of();
        }
        List<Long> publisherIds = notices.stream().map(Notice::getPublisherId).distinct().toList();
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(publisherIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        return notices.stream().map(n -> {
            NoticeVO vo = new NoticeVO();
            vo.setId(n.getId());
            vo.setTitle(n.getTitle());
            vo.setContent(n.getContent());
            vo.setCreatedAt(n.getCreatedAt());
            SysUser publisher = userMap.get(n.getPublisherId());
            vo.setPublisherName(publisher == null ? "饭堂" : publisher.getRealName());
            return vo;
        }).sorted(Comparator.comparing(NoticeVO::getId).reversed()).toList();
    }

    private long nullSafe(Long value) {
        return value == null ? 0L : value;
    }
}
