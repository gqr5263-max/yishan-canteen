package com.yishan.canteen.controller;

import com.yishan.canteen.common.PageResult;
import com.yishan.canteen.common.Result;
import com.yishan.canteen.dto.ElderDTO;
import com.yishan.canteen.security.RequireRole;
import com.yishan.canteen.service.ElderService;
import com.yishan.canteen.vo.ElderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 长者档案接口（4-6）
 */
@Tag(name = "02 长者档案", description = "建档、修改与名单查询")
@RestController
@RequestMapping("/elders")
@RequiredArgsConstructor
@Validated
public class ElderController {

    private final ElderService elderService;

    @Operation(summary = "分页查询长者档案（本人/家属仅可见名下档案）")
    @GetMapping
    @RequireRole({"ADMIN", "STAFF", "ELDER", "FAMILY"})
    public Result<PageResult<ElderVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) long page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String community) {
        return Result.ok(elderService.page(page, size, keyword, community));
    }

    @Operation(summary = "新增长者档案")
    @PostMapping
    @RequireRole({"ADMIN", "ELDER", "FAMILY"})
    public Result<ElderVO> create(@Valid @RequestBody ElderDTO dto) {
        return Result.ok("建档成功", elderService.create(dto));
    }

    @Operation(summary = "修改长者档案")
    @PutMapping("/{id}")
    @RequireRole({"ADMIN", "ELDER", "FAMILY"})
    public Result<ElderVO> update(@PathVariable Long id, @Valid @RequestBody ElderDTO dto) {
        return Result.ok("保存成功", elderService.update(id, dto));
    }
}
