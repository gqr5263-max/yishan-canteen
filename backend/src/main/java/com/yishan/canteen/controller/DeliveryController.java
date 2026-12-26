package com.yishan.canteen.controller;

import com.yishan.canteen.common.Result;
import com.yishan.canteen.security.RequireRole;
import com.yishan.canteen.service.DeliveryService;
import com.yishan.canteen.vo.DeliveryBoardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 配送与取餐核销接口（14-15）
 */
@Tag(name = "05 配送核销", description = "配送工作台与送达核销")
@RestController
@RequestMapping("/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Operation(summary = "配送工作台：待接单池 + 我的配送中")
    @GetMapping("/todo")
    @RequireRole({"ADMIN", "STAFF", "COURIER"})
    public Result<DeliveryBoardVO> todo() {
        return Result.ok(deliveryService.board());
    }

    @Operation(summary = "送达核销（送餐订单）/ 取餐核销（堂食订单）")
    @PutMapping("/{orderId}/complete")
    @RequireRole({"ADMIN", "STAFF", "COURIER"})
    public Result<Void> complete(@PathVariable Long orderId,
                                 @RequestParam(required = false) String remark) {
        deliveryService.complete(orderId, remark);
        return Result.ok("核销成功", null);
    }
}
