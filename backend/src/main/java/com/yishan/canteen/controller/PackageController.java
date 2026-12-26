package com.yishan.canteen.controller;

import com.yishan.canteen.common.Result;
import com.yishan.canteen.dto.PackageDTO;
import com.yishan.canteen.dto.StatusDTO;
import com.yishan.canteen.entity.MealPackage;
import com.yishan.canteen.security.RequireRole;
import com.yishan.canteen.service.PackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 助餐套餐接口（7-9）
 */
@Tag(name = "03 助餐套餐", description = "套餐列表、新增与上下架")
@RestController
@RequestMapping("/packages")
@RequiredArgsConstructor
public class PackageController {

    private final PackageService packageService;

    @Operation(summary = "查询套餐列表（长者仅可见已上架套餐）")
    @GetMapping
    public Result<List<MealPackage>> list(@RequestParam(required = false) String mealType,
                                          @RequestParam(required = false) String keyword) {
        return Result.ok(packageService.list(mealType, keyword));
    }

    @Operation(summary = "新增助餐套餐")
    @PostMapping
    @RequireRole({"ADMIN", "STAFF"})
    public Result<MealPackage> create(@Valid @RequestBody PackageDTO dto) {
        return Result.ok("套餐已创建", packageService.create(dto));
    }

    @Operation(summary = "上架 / 下架套餐")
    @PutMapping("/{id}/status")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
        packageService.changeStatus(id, dto.getStatus());
        return Result.ok(dto.getStatus() == 1 ? "套餐已上架" : "套餐已下架", null);
    }
}
