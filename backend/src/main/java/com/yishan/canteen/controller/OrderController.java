package com.yishan.canteen.controller;

import com.yishan.canteen.common.PageResult;
import com.yishan.canteen.common.Result;
import com.yishan.canteen.dto.OrderCreateDTO;
import com.yishan.canteen.security.RequireRole;
import com.yishan.canteen.service.OrderService;
import com.yishan.canteen.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 预约订单接口（10-13）
 */
@Tag(name = "04 预约订单", description = "下单、订单查询、取消与接单")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "预约下单（自动计算补贴抵扣）")
    @PostMapping
    @RequireRole({"ADMIN", "STAFF", "ELDER", "FAMILY"})
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok("预约成功", orderService.create(dto));
    }

    @Operation(summary = "分页查询订单（按角色自动收窄可见范围）")
    @GetMapping
    public Result<PageResult<OrderVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) long page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mealDate,
            @RequestParam(required = false) String keyword) {
        return Result.ok(orderService.page(page, size, status, mealDate, keyword));
    }

    @Operation(summary = "取消订单（自动退回补贴与库存）")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return Result.ok("订单已取消", null);
    }

    @Operation(summary = "饭堂接单")
    @PutMapping("/{id}/confirm")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return Result.ok("接单成功", null);
    }
}
