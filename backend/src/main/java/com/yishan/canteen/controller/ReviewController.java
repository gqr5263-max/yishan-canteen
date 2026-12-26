package com.yishan.canteen.controller;

import com.yishan.canteen.common.PageResult;
import com.yishan.canteen.common.Result;
import com.yishan.canteen.dto.ReviewDTO;
import com.yishan.canteen.security.RequireRole;
import com.yishan.canteen.service.ReviewService;
import com.yishan.canteen.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务评价接口（16-17）
 */
@Tag(name = "06 服务评价", description = "提交评价与评价列表")
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@Validated
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "提交评价（一单一评）")
    @PostMapping
    @RequireRole({"ADMIN", "ELDER", "FAMILY"})
    public Result<ReviewVO> create(@Valid @RequestBody ReviewDTO dto) {
        return Result.ok("感谢您的评价", reviewService.create(dto));
    }

    @Operation(summary = "分页查询评价")
    @GetMapping
    public Result<PageResult<ReviewVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) long page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size,
            @RequestParam(required = false) Integer score,
            @RequestParam(required = false) Long packageId) {
        return Result.ok(reviewService.page(page, size, score, packageId));
    }
}
