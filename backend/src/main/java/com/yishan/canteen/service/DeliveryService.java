package com.yishan.canteen.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yishan.canteen.common.BizException;
import com.yishan.canteen.entity.DeliveryTask;
import com.yishan.canteen.entity.MealOrder;
import com.yishan.canteen.mapper.DeliveryTaskMapper;
import com.yishan.canteen.mapper.MealOrderMapper;
import com.yishan.canteen.security.RoleCode;
import com.yishan.canteen.security.UserContext;
import com.yishan.canteen.vo.DeliveryBoardVO;
import com.yishan.canteen.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 配送与取餐核销服务
 */
@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryTaskMapper taskMapper;
    private final MealOrderMapper orderMapper;
    private final OrderService orderService;

    /**
     * 配送工作台数据：待配送任务池 + 我今日已送达的订单
     */
    public DeliveryBoardVO board() {
        DeliveryBoardVO board = new DeliveryBoardVO();

        List<DeliveryTask> waiting = taskMapper.selectList(Wrappers.<DeliveryTask>lambdaQuery()
                .eq(DeliveryTask::getStatus, "WAITING")
                .orderByAsc(DeliveryTask::getId));
        board.setAvailable(toOrderList(waiting));

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        List<DeliveryTask> finished = taskMapper.selectList(Wrappers.<DeliveryTask>lambdaQuery()
                .eq(DeliveryTask::getStatus, "FINISHED")
                .eq(DeliveryTask::getCourierId, UserContext.userId())
                .ge(DeliveryTask::getFinishTime, todayStart)
                .orderByDesc(DeliveryTask::getFinishTime));
        board.setMine(toOrderList(finished));
        board.setFinishedToday(finished.size());
        return board;
    }

    /**
     * 核销：送餐订单完成配送；堂食订单由饭堂员工核销取餐。
     * 配送员对未接单的任务调用该接口时，视为「接单并送达」一次完成。
     */
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long orderId, String remark) {
        MealOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (OrderService.ST_COMPLETED.equals(order.getStatus())) {
            throw BizException.of("该订单已完成核销，请勿重复操作");
        }
        if (OrderService.ST_CANCELLED.equals(order.getStatus())) {
            throw BizException.of("该订单已取消，无法核销");
        }

        DeliveryTask task = taskMapper.selectOne(Wrappers.<DeliveryTask>lambdaQuery()
                .eq(DeliveryTask::getOrderId, orderId));

        boolean staff = UserContext.isAdmin() || RoleCode.STAFF.equals(UserContext.role());
        boolean courier = RoleCode.COURIER.equals(UserContext.role());

        if (task == null) {
            // 堂食自取订单：仅饭堂人员可核销
            if (!staff) {
                throw BizException.forbidden("堂食订单需由饭堂工作人员核销取餐码");
            }
        } else {
            if (!staff && !courier) {
                throw BizException.forbidden("无权核销该配送任务");
            }
            if (courier && task.getCourierId() != null
                    && !Objects.equals(task.getCourierId(), UserContext.userId())) {
                throw BizException.forbidden("该订单已被其他配送员接单");
            }
            LocalDateTime now = LocalDateTime.now();
            DeliveryTask update = new DeliveryTask();
            update.setId(task.getId());
            update.setStatus("FINISHED");
            update.setFinishTime(now);
            if (task.getCourierId() == null) {
                update.setCourierId(UserContext.userId());
                update.setAcceptTime(now);
            }
            if (StringUtils.hasText(remark)) {
                update.setRemark(remark);
            }
            taskMapper.updateById(update);
        }

        MealOrder orderUpdate = new MealOrder();
        orderUpdate.setId(orderId);
        orderUpdate.setStatus(OrderService.ST_COMPLETED);
        orderUpdate.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(orderUpdate);
    }

    private List<OrderVO> toOrderList(List<DeliveryTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> orderIds = tasks.stream().map(DeliveryTask::getOrderId).toList();
        List<MealOrder> orders = orderMapper.selectBatchIds(orderIds);
        return orderService.assemble(orders);
    }
}
