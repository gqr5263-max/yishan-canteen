package com.yishan.canteen.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yishan.canteen.common.BizException;
import com.yishan.canteen.common.DictUtil;
import com.yishan.canteen.common.PageResult;
import com.yishan.canteen.dto.OrderCreateDTO;
import com.yishan.canteen.entity.DeliveryTask;
import com.yishan.canteen.entity.ElderProfile;
import com.yishan.canteen.entity.MealOrder;
import com.yishan.canteen.entity.MealPackage;
import com.yishan.canteen.entity.Review;
import com.yishan.canteen.entity.SubsidyRecord;
import com.yishan.canteen.entity.SysUser;
import com.yishan.canteen.mapper.DeliveryTaskMapper;
import com.yishan.canteen.mapper.ElderProfileMapper;
import com.yishan.canteen.mapper.MealOrderMapper;
import com.yishan.canteen.mapper.MealPackageMapper;
import com.yishan.canteen.mapper.ReviewMapper;
import com.yishan.canteen.mapper.SubsidyRecordMapper;
import com.yishan.canteen.mapper.SysUserMapper;
import com.yishan.canteen.security.RoleCode;
import com.yishan.canteen.security.UserContext;
import com.yishan.canteen.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 预约订单服务：下单、查询、取消、接单。
 * 核心逻辑：补贴抵扣计算 + 库存原子扣减 + 订单状态机校验 + 数据权限过滤。
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final MealOrderMapper orderMapper;
    private final ElderProfileMapper elderMapper;
    private final MealPackageMapper packageMapper;
    private final SubsidyRecordMapper subsidyMapper;
    private final DeliveryTaskMapper taskMapper;
    private final ReviewMapper reviewMapper;
    private final SysUserMapper userMapper;

    @Value("${yishan.delivery.fee:2.00}")
    private BigDecimal deliveryFee;

    @Value("${yishan.subsidy.class-a-amount:6.00}")
    private BigDecimal classAAmount;

    @Value("${yishan.subsidy.class-b-amount:4.00}")
    private BigDecimal classBAmount;

    /** 订单状态常量 */
    public static final String ST_PENDING = "PENDING";
    public static final String ST_ACCEPTED = "ACCEPTED";
    public static final String ST_DELIVERING = "DELIVERING";
    public static final String ST_COMPLETED = "COMPLETED";
    public static final String ST_CANCELLED = "CANCELLED";

    // ------------------------------------------------------------------
    // 下单
    // ------------------------------------------------------------------
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(OrderCreateDTO dto) {
        ElderProfile elder = elderMapper.selectById(dto.getElderId());
        if (elder == null) {
            throw BizException.notFound("长者档案不存在");
        }
        if (!UserContext.isAdmin() && !Objects.equals(elder.getUserId(), UserContext.userId())) {
            throw BizException.forbidden("只能为本人或家属名下的长者预约用餐");
        }

        MealPackage pkg = packageMapper.selectById(dto.getPackageId());
        if (pkg == null) {
            throw BizException.notFound("套餐不存在");
        }
        if (pkg.getStatus() == null || pkg.getStatus() == 0) {
            throw BizException.of("该套餐已下架，请选择其他套餐");
        }

        // 防止同一长者同一天同一餐次重复预约
        Long duplicated = orderMapper.selectCount(Wrappers.<MealOrder>lambdaQuery()
                .eq(MealOrder::getElderId, dto.getElderId())
                .eq(MealOrder::getMealDate, dto.getMealDate())
                .eq(MealOrder::getMealType, pkg.getMealType())
                .ne(MealOrder::getStatus, ST_CANCELLED));
        if (duplicated != null && duplicated > 0) {
            throw BizException.of("该长者当天该餐次已有预约，请勿重复下单");
        }

        int quantity = dto.getQuantity();
        BigDecimal unitPrice = pkg.getPrice();
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = "DELIVERY".equals(dto.getDeliveryType())
                ? deliveryFee.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        BigDecimal balance = elder.getSubsidyBalance() == null ? BigDecimal.ZERO : elder.getSubsidyBalance();
        BigDecimal cap = resolveSubsidyCap(elder.getSubsidyType());
        // 补贴不得超过本单菜品金额，也不得超过账户余额
        BigDecimal subsidy = cap.min(subtotal).min(balance).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(fee).subtract(subsidy).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        // 库存原子扣减：条件更新，影响行数为 0 即库存不足，避免并发超卖
        int updated = packageMapper.update(null, Wrappers.<MealPackage>lambdaUpdate()
                .setSql("stock = stock - " + quantity)
                .eq(MealPackage::getId, pkg.getId())
                .ge(MealPackage::getStock, quantity));
        if (updated == 0) {
            throw BizException.of("该套餐剩余份数不足，请减少份数或改选其他套餐");
        }

        MealOrder order = new MealOrder();
        order.setOrderNo(generateOrderNo());
        order.setElderId(elder.getId());
        order.setPackageId(pkg.getId());
        order.setMealDate(dto.getMealDate());
        order.setMealType(pkg.getMealType());
        order.setQuantity(quantity);
        order.setUnitPrice(unitPrice);
        order.setSubsidyAmount(subsidy);
        order.setTotalAmount(total);
        order.setDeliveryType(dto.getDeliveryType());
        order.setAddress("DELIVERY".equals(dto.getDeliveryType()) ? elder.getAddress() : null);
        order.setPickupCode(String.valueOf(ThreadLocalRandom.current().nextInt(1000, 10000)));
        order.setStatus(ST_PENDING);
        order.setRemark(dto.getRemark());
        order.setDeleted(0);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        // 扣减补贴余额并落流水，保证每一笔抵扣都可追溯
        if (subsidy.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal after = balance.subtract(subsidy);
            ElderProfile elderUpdate = new ElderProfile();
            elderUpdate.setId(elder.getId());
            elderUpdate.setSubsidyBalance(after);
            elderMapper.updateById(elderUpdate);

            SubsidyRecord record = new SubsidyRecord();
            record.setElderId(elder.getId());
            record.setOrderId(order.getId());
            record.setType("CONSUME");
            record.setAmount(subsidy);
            record.setBalanceAfter(after);
            record.setRemark(elder.getSubsidyType() + "助餐补贴抵扣");
            record.setCreatedAt(LocalDateTime.now());
            subsidyMapper.insert(record);
        }

        // 送餐上门才生成配送任务
        if ("DELIVERY".equals(dto.getDeliveryType())) {
            DeliveryTask task = new DeliveryTask();
            task.setOrderId(order.getId());
            task.setStatus("WAITING");
            taskMapper.insert(task);
        }

        return toVO(order, Map.of(elder.getId(), elder), Map.of(pkg.getId(), pkg),
                Collections.emptyMap(), Collections.emptyMap());
    }

    // ------------------------------------------------------------------
    // 分页查询（按角色收窄数据范围）
    // ------------------------------------------------------------------
    public PageResult<OrderVO> page(long page, long size, String status, LocalDate mealDate, String keyword) {
        String role = UserContext.role();
        LambdaQueryWrapper<MealOrder> wrapper = Wrappers.<MealOrder>lambdaQuery()
                .eq(StringUtils.hasText(status), MealOrder::getStatus, status)
                .eq(mealDate != null, MealOrder::getMealDate, mealDate)
                .orderByDesc(MealOrder::getId);

        // 长者与家属：仅限名下长者档案的订单
        if (RoleCode.ELDER.equals(role) || RoleCode.FAMILY.equals(role)) {
            List<Long> elderIds = elderMapper.selectList(Wrappers.<ElderProfile>lambdaQuery()
                            .select(ElderProfile::getId)
                            .eq(ElderProfile::getUserId, UserContext.userId()))
                    .stream().map(ElderProfile::getId).toList();
            if (elderIds.isEmpty()) {
                return PageResult.of(0, page, size, Collections.emptyList());
            }
            wrapper.in(MealOrder::getElderId, elderIds);
        }

        // 配送员：仅限分配给自己的订单
        if (RoleCode.COURIER.equals(role)) {
            List<Long> orderIds = taskMapper.selectList(Wrappers.<DeliveryTask>lambdaQuery()
                            .select(DeliveryTask::getOrderId)
                            .eq(DeliveryTask::getCourierId, UserContext.userId()))
                    .stream().map(DeliveryTask::getOrderId).toList();
            if (orderIds.isEmpty()) {
                return PageResult.of(0, page, size, Collections.emptyList());
            }
            wrapper.in(MealOrder::getId, orderIds);
        }

        // 关键词：订单号或长者姓名
        if (StringUtils.hasText(keyword)) {
            List<Long> matchedElderIds = elderMapper.selectList(Wrappers.<ElderProfile>lambdaQuery()
                            .select(ElderProfile::getId)
                            .like(ElderProfile::getName, keyword))
                    .stream().map(ElderProfile::getId).toList();
            wrapper.and(w -> {
                w.like(MealOrder::getOrderNo, keyword);
                if (!matchedElderIds.isEmpty()) {
                    w.or().in(MealOrder::getElderId, matchedElderIds);
                }
            });
        }

        Page<MealOrder> result = orderMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), assemble(result.getRecords()));
    }

    // ------------------------------------------------------------------
    // 取消订单
    // ------------------------------------------------------------------
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId) {
        MealOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        ElderProfile elder = elderMapper.selectById(order.getElderId());
        boolean owner = elder != null && Objects.equals(elder.getUserId(), UserContext.userId());
        if (!owner && !UserContext.isAdmin() && !RoleCode.STAFF.equals(UserContext.role())) {
            throw BizException.forbidden("无权取消该订单");
        }
        if (ST_COMPLETED.equals(order.getStatus()) || ST_CANCELLED.equals(order.getStatus())) {
            throw BizException.of("该订单已结束，无法取消");
        }
        if (ST_DELIVERING.equals(order.getStatus())) {
            throw BizException.of("餐品已在配送途中，请直接联系配送员");
        }

        MealOrder update = new MealOrder();
        update.setId(orderId);
        update.setStatus(ST_CANCELLED);
        update.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(update);

        // 回滚补贴余额
        if (order.getSubsidyAmount() != null && order.getSubsidyAmount().compareTo(BigDecimal.ZERO) > 0 && elder != null) {
            BigDecimal balance = elder.getSubsidyBalance() == null ? BigDecimal.ZERO : elder.getSubsidyBalance();
            BigDecimal after = balance.add(order.getSubsidyAmount());
            ElderProfile elderUpdate = new ElderProfile();
            elderUpdate.setId(elder.getId());
            elderUpdate.setSubsidyBalance(after);
            elderMapper.updateById(elderUpdate);

            SubsidyRecord record = new SubsidyRecord();
            record.setElderId(elder.getId());
            record.setOrderId(order.getId());
            record.setType("RECHARGE");
            record.setAmount(order.getSubsidyAmount());
            record.setBalanceAfter(after);
            record.setRemark("订单取消，补贴退回");
            record.setCreatedAt(LocalDateTime.now());
            subsidyMapper.insert(record);
        }

        // 归还库存
        packageMapper.update(null, Wrappers.<MealPackage>lambdaUpdate()
                .setSql("stock = stock + " + order.getQuantity())
                .eq(MealPackage::getId, order.getPackageId()));

        // 撤销未完成的配送任务
        taskMapper.delete(Wrappers.<DeliveryTask>lambdaQuery().eq(DeliveryTask::getOrderId, orderId));
    }

    // ------------------------------------------------------------------
    // 饭堂接单
    // ------------------------------------------------------------------
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long orderId) {
        MealOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (!ST_PENDING.equals(order.getStatus())) {
            throw BizException.of("仅待接单状态的订单可以接单");
        }
        MealOrder update = new MealOrder();
        update.setId(orderId);
        update.setStatus(ST_ACCEPTED);
        update.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(update);
    }

    // ------------------------------------------------------------------
    // 内部工具
    // ------------------------------------------------------------------

    /** 批量装配 VO，避免逐条查询造成 N+1 */
    public List<OrderVO> assemble(List<MealOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> elderIds = orders.stream().map(MealOrder::getElderId).collect(Collectors.toSet());
        Set<Long> packageIds = orders.stream().map(MealOrder::getPackageId).collect(Collectors.toSet());
        List<Long> orderIds = orders.stream().map(MealOrder::getId).toList();

        Map<Long, ElderProfile> elderMap = elderMapper.selectBatchIds(elderIds).stream()
                .collect(Collectors.toMap(ElderProfile::getId, Function.identity()));
        Map<Long, MealPackage> packageMap = packageMapper.selectBatchIds(packageIds).stream()
                .collect(Collectors.toMap(MealPackage::getId, Function.identity()));

        Map<Long, DeliveryTask> taskMap = taskMapper.selectList(Wrappers.<DeliveryTask>lambdaQuery()
                        .in(DeliveryTask::getOrderId, orderIds))
                .stream().collect(Collectors.toMap(DeliveryTask::getOrderId, Function.identity()));

        Set<Long> courierIds = taskMap.values().stream()
                .map(DeliveryTask::getCourierId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, SysUser> courierMap = courierIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectBatchIds(courierIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        Set<Long> reviewedOrderIds = reviewMapper.selectList(Wrappers.<Review>lambdaQuery()
                        .select(Review::getOrderId)
                        .in(Review::getOrderId, orderIds))
                .stream().map(Review::getOrderId).collect(Collectors.toSet());

        List<OrderVO> list = new ArrayList<>(orders.size());
        for (MealOrder order : orders) {
            OrderVO vo = toVO(order, elderMap, packageMap, taskMap, courierMap);
            vo.setReviewable(ST_COMPLETED.equals(order.getStatus()) && !reviewedOrderIds.contains(order.getId()));
            list.add(vo);
        }
        return list;
    }

    private OrderVO toVO(MealOrder order,
                         Map<Long, ElderProfile> elderMap,
                         Map<Long, MealPackage> packageMap,
                         Map<Long, DeliveryTask> taskMap,
                         Map<Long, SysUser> courierMap) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setElderId(order.getElderId());
        vo.setPackageId(order.getPackageId());
        vo.setMealDate(order.getMealDate());
        vo.setMealType(order.getMealType());
        vo.setMealTypeName(DictUtil.mealType(order.getMealType()));
        vo.setQuantity(order.getQuantity());
        vo.setUnitPrice(order.getUnitPrice());
        vo.setSubsidyAmount(order.getSubsidyAmount());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDeliveryType(order.getDeliveryType());
        vo.setDeliveryTypeName(DictUtil.deliveryType(order.getDeliveryType()));
        vo.setAddress(order.getAddress());
        vo.setPickupCode(order.getPickupCode());
        vo.setStatus(order.getStatus());
        vo.setStatusName(DictUtil.orderStatus(order.getStatus()));
        vo.setRemark(order.getRemark());
        vo.setCreatedAt(order.getCreatedAt());

        ElderProfile elder = elderMap.get(order.getElderId());
        if (elder != null) {
            vo.setElderName(elder.getName());
            vo.setElderCommunity(elder.getCommunity());
        }
        MealPackage pkg = packageMap.get(order.getPackageId());
        if (pkg != null) {
            vo.setPackageName(pkg.getName());
            vo.setPackageImage(pkg.getImageUrl());
            vo.setPackageSuitTag(pkg.getSuitTag());
        }
        DeliveryTask task = taskMap.get(order.getId());
        if (task != null && task.getCourierId() != null) {
            SysUser courier = courierMap.get(task.getCourierId());
            vo.setCourierName(courier == null ? null : courier.getRealName());
        }
        return vo;
    }

    private BigDecimal resolveSubsidyCap(String subsidyType) {
        if ("A类".equals(subsidyType)) {
            return classAAmount;
        }
        if ("B类".equals(subsidyType)) {
            return classBAmount;
        }
        return BigDecimal.ZERO;
    }

    private String generateOrderNo() {
        return "YS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(100, 1000);
    }
}
