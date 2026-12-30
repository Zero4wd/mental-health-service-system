package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.MoodCheckinDTO;
import com.mentalhealth.entity.MoodCheckin;
import com.mentalhealth.service.MoodService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生端 - 心情打卡
 */
@RestController
@RequestMapping("/api/mood")
@RoleRequired
public class MoodController {

    private final MoodService moodService;

    public MoodController(MoodService moodService) {
        this.moodService = moodService;
    }

    /** 心情打卡 */
    @PostMapping("/checkin")
    public Result<Void> checkin(@Valid @RequestBody MoodCheckinDTO dto) {
        moodService.checkin(AuthContext.getUserId(), dto);
        return Result.success();
    }

    /** 今日打卡 */
    @GetMapping("/today")
    public Result<MoodCheckin> today() {
        return Result.success(moodService.today(AuthContext.getUserId()));
    }

    /** 打卡历史 */
    @GetMapping("/history")
    public Result<PageResult<MoodCheckin>> history(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int size) {
        return Result.success(moodService.history(AuthContext.getUserId(), page, size));
    }

    /** 情绪趋势 */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(moodService.trend(AuthContext.getUserId(), days));
    }

    /** 周期情绪趋势（week/month/quarter） */
    @GetMapping("/trend/period")
    public Result<List<Map<String, Object>>> period(@RequestParam String period,
                                                    @RequestParam String start,
                                                    @RequestParam String end) {
        return Result.success(moodService.periodTrend(AuthContext.getUserId(), period, start, end));
    }

    /** 情绪汇总 */
    @GetMapping("/trend/summary")
    public Result<Map<String, Object>> summary(@RequestParam String start,
                                               @RequestParam String end) {
        return Result.success(moodService.periodSummary(AuthContext.getUserId(), start, end));
    }
}
