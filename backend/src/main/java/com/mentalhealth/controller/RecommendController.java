package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.entity.Recommendation;
import com.mentalhealth.service.RecommendService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端 - 个性化推荐
 */
@RestController
@RequestMapping("/api/recommend")
@RoleRequired
public class RecommendController {

    private final RecommendService recommendService;

    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    /** 生成推荐 */
    @PostMapping("/generate")
    public Result<List<Recommendation>> generate() {
        return Result.success(recommendService.generate(AuthContext.getUserId()));
    }

    /** 我的推荐 */
    @GetMapping("/my")
    public Result<List<Recommendation>> my() {
        return Result.success(recommendService.myRecommendations(AuthContext.getUserId()));
    }

    /**
     * 推荐列表（对应文档 GET /api/recommend/list）
     * 与 /my 功能完全一致，仅路径别名
     */
    @GetMapping("/list")
    public Result<List<Recommendation>> list() {
        return Result.success(recommendService.myRecommendations(AuthContext.getUserId()));
    }
}
