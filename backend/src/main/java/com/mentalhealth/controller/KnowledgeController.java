package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.entity.Knowledge;
import com.mentalhealth.entity.KnowledgeCategory;
import com.mentalhealth.service.KnowledgeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生端 - 心理知识
 */
@RestController
@RequestMapping("/api/knowledge")
@RoleRequired
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    /** 知识分类 */
    @GetMapping("/categories")
    public Result<List<KnowledgeCategory>> categories() {
        return Result.success(knowledgeService.categories());
    }

    /** 知识列表 */
    @GetMapping("/list")
    public Result<PageResult<Knowledge>> list(@RequestParam(required = false) Long categoryId,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.success(knowledgeService.list(categoryId, keyword, 1, page, size));
    }

    /** 知识详情（含当前用户收藏状态） */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(knowledgeService.detail(id, AuthContext.getUserId()));
    }

    /** 收藏文章 */
    @PostMapping("/{id}/favorite")
    public Result<Void> favorite(@PathVariable Long id) {
        knowledgeService.favorite(AuthContext.getUserId(), id);
        return Result.success();
    }

    /** 取消收藏 */
    @DeleteMapping("/{id}/favorite")
    public Result<Void> unfavorite(@PathVariable Long id) {
        knowledgeService.unfavorite(AuthContext.getUserId(), id);
        return Result.success();
    }

    /** 是否已收藏 */
    @GetMapping("/{id}/favorite")
    public Result<Boolean> favorited(@PathVariable Long id) {
        return Result.success(knowledgeService.isFavorited(AuthContext.getUserId(), id));
    }

    /** 我的收藏列表 */
    @GetMapping("/my/favorites")
    public Result<List<Knowledge>> myFavorites() {
        return Result.success(knowledgeService.myFavorites(AuthContext.getUserId()));
    }

    /** 我的浏览记录（浏览行为采集结果） */
    @GetMapping("/my/views")
    public Result<List<Map<String, Object>>> myViews(@RequestParam(defaultValue = "20") int limit) {
        return Result.success(knowledgeService.myViews(AuthContext.getUserId(), limit));
    }
}
