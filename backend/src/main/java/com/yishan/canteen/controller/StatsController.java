package com.yishan.canteen.controller;

import com.yishan.canteen.common.Result;
import com.yishan.canteen.security.RequireRole;
import com.yishan.canteen.service.StatsService;
import com.yishan.canteen.vo.StatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营看板接口（18）
 */
@Tag(name = "07 运营看板", description = "经营数据统计")
@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "运营看板数据")
    @GetMapping("/overview")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<StatsVO> overview() {
        return Result.ok(statsService.overview());
    }
}
