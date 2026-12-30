package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 心理知识服务
 */
public interface KnowledgeService {

    List<KnowledgeCategory> categories();

    PageResult<Knowledge> list(Long categoryId, String keyword, Integer status, int page, int size);

    /** 管理端知识库统计（总数 / 发布数 / 草稿数 / 浏览量 / 分类分布） */
    Map<String, Object> adminStats();

    Map<String, Object> detail(Long id, Long userId);

    void create(Knowledge knowledge);

    void update(Knowledge knowledge);

    void delete(Long id);

    /** 新增知识分类 */
    void createCategory(KnowledgeCategory category);

    /** 修改知识分类 */
    void updateCategory(KnowledgeCategory category);

    /** 删除知识分类 */
    void deleteCategory(Long id);

    /** 收藏文章（幂等，重复收藏不报错） */
    void favorite(Long userId, Long knowledgeId);

    /** 取消收藏 */
    void unfavorite(Long userId, Long knowledgeId);

    /** 是否已收藏 */
    boolean isFavorited(Long userId, Long knowledgeId);

    /** 我的收藏列表 */
    List<Knowledge> myFavorites(Long userId);

    /** 我的浏览记录（最近 limit 条） */
    List<Map<String, Object>> myViews(Long userId, int limit);
}
