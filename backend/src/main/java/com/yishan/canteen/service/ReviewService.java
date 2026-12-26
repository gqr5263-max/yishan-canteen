package com.yishan.canteen.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yishan.canteen.common.BizException;
import com.yishan.canteen.common.PageResult;
import com.yishan.canteen.dto.ReviewDTO;
import com.yishan.canteen.entity.ElderProfile;
import com.yishan.canteen.entity.MealOrder;
import com.yishan.canteen.entity.MealPackage;
import com.yishan.canteen.entity.Review;
import com.yishan.canteen.mapper.ElderProfileMapper;
import com.yishan.canteen.mapper.MealOrderMapper;
import com.yishan.canteen.mapper.MealPackageMapper;
import com.yishan.canteen.mapper.ReviewMapper;
import com.yishan.canteen.security.UserContext;
import com.yishan.canteen.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 助餐评价服务
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final MealOrderMapper orderMapper;
    private final ElderProfileMapper elderMapper;
    private final MealPackageMapper packageMapper;

    @Transactional(rollbackFor = Exception.class)
    public ReviewVO create(ReviewDTO dto) {
        MealOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (!OrderService.ST_COMPLETED.equals(order.getStatus())) {
            throw BizException.of("用餐完成后才能评价");
        }
        ElderProfile elder = elderMapper.selectById(order.getElderId());
        if (!UserContext.isAdmin() && (elder == null || !Objects.equals(elder.getUserId(), UserContext.userId()))) {
            throw BizException.forbidden("只能评价自己名下的订单");
        }
        Long exists = reviewMapper.selectCount(Wrappers.<Review>lambdaQuery()
                .eq(Review::getOrderId, dto.getOrderId()));
        if (exists != null && exists > 0) {
            throw BizException.of("该订单已评价，感谢您的反馈");
        }

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setElderId(order.getElderId());
        review.setScore(dto.getScore());
        review.setContent(dto.getContent());
        review.setStatus(1);
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);

        return assemble(List.of(review)).get(0);
    }

    public PageResult<ReviewVO> page(long page, long size, Integer score, Long packageId) {
        LambdaQueryWrapper<Review> wrapper = Wrappers.<Review>lambdaQuery()
                .eq(Review::getStatus, 1)
                .eq(score != null, Review::getScore, score)
                .orderByDesc(Review::getId);

        if (packageId != null) {
            List<Long> orderIds = orderMapper.selectList(Wrappers.<MealOrder>lambdaQuery()
                            .select(MealOrder::getId)
                            .eq(MealOrder::getPackageId, packageId))
                    .stream().map(MealOrder::getId).toList();
            if (orderIds.isEmpty()) {
                return PageResult.of(0, page, size, Collections.emptyList());
            }
            wrapper.in(Review::getOrderId, orderIds);
        }

        Page<Review> result = reviewMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), assemble(result.getRecords()));
    }

    /** 批量装配，姓名脱敏为「陈*芳」形式 */
    private List<ReviewVO> assemble(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> orderIds = reviews.stream().map(Review::getOrderId).toList();
        Map<Long, MealOrder> orderMap = orderMapper.selectBatchIds(orderIds).stream()
                .collect(Collectors.toMap(MealOrder::getId, Function.identity()));
        Map<Long, ElderProfile> elderMap = elderMapper.selectBatchIds(
                        reviews.stream().map(Review::getElderId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(ElderProfile::getId, Function.identity()));
        Set<Long> packageIds = orderMap.values().stream().map(MealOrder::getPackageId).collect(Collectors.toSet());
        Map<Long, MealPackage> packageMap = packageIds.isEmpty() ? Collections.emptyMap()
                : packageMapper.selectBatchIds(packageIds).stream()
                .collect(Collectors.toMap(MealPackage::getId, Function.identity()));

        List<ReviewVO> list = new ArrayList<>(reviews.size());
        for (Review review : reviews) {
            ReviewVO vo = new ReviewVO();
            vo.setId(review.getId());
            vo.setOrderId(review.getOrderId());
            vo.setScore(review.getScore());
            vo.setContent(review.getContent());
            vo.setReply(review.getReply());
            vo.setCreatedAt(review.getCreatedAt());

            MealOrder order = orderMap.get(review.getOrderId());
            if (order != null) {
                vo.setOrderNo(order.getOrderNo());
                MealPackage pkg = packageMap.get(order.getPackageId());
                vo.setPackageName(pkg == null ? null : pkg.getName());
            }
            ElderProfile elder = elderMap.get(review.getElderId());
            if (elder != null) {
                vo.setElderName(maskName(elder.getName()));
            }
            list.add(vo);
        }
        return list;
    }

    private String maskName(String name) {
        if (name == null || name.isEmpty()) {
            return "匿名长者";
        }
        if (name.length() == 1) {
            return name + "*";
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }
}
