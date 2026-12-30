package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.entity.Knowledge;
import com.mentalhealth.entity.KnowledgeCategory;
import com.mentalhealth.entity.KnowledgeFavorite;
import com.mentalhealth.mapper.KnowledgeCategoryMapper;
import com.mentalhealth.mapper.KnowledgeFavoriteMapper;
import com.mentalhealth.mapper.KnowledgeMapper;
import com.mentalhealth.mapper.KnowledgeViewMapper;
import com.mentalhealth.service.KnowledgeService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 心理知识服务实现
 */
@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    private final KnowledgeMapper knowledgeMapper;
    private final KnowledgeCategoryMapper categoryMapper;
    private final LogService logService;
    private final KnowledgeFavoriteMapper favoriteMapper;
    private final KnowledgeViewMapper viewMapper;

    public KnowledgeServiceImpl(KnowledgeMapper knowledgeMapper, KnowledgeCategoryMapper categoryMapper,
                                LogService logService, KnowledgeFavoriteMapper favoriteMapper,
                                KnowledgeViewMapper viewMapper) {
        this.knowledgeMapper = knowledgeMapper;
        this.categoryMapper = categoryMapper;
        this.logService = logService;
        this.favoriteMapper = favoriteMapper;
        this.viewMapper = viewMapper;
    }

    @Override
    public List<KnowledgeCategory> categories() {
        return categoryMapper.selectAll();
    }

    @Override
    public Map<String, Object> adminStats() {
        Map<String, Object> result = new HashMap<>();
        long total = knowledgeMapper.countAll();
        long published = knowledgeMapper.countList(null, null, 1);
        long draft = knowledgeMapper.countList(null, null, 0);

        long totalViews = 0;
        List<Map<String, Object>> groupList = knowledgeMapper.countGroupByCategory();
        for (Map<String, Object> row : groupList) {
            Object v = row.get("viewCount");
            if (v instanceof Number) {
                totalViews += ((Number) v).longValue();
            }
        }

        result.put("totalCount", total);
        result.put("publishedCount", published);
        result.put("draftCount", draft);
        result.put("totalViews", totalViews);
        result.put("categoryCount", categoryMapper.selectAll().size());
        result.put("categoryStats", groupList);
        return result;
    }

    @Override
    public PageResult<Knowledge> list(Long categoryId, String keyword, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Knowledge> list = knowledgeMapper.selectList(categoryId, keyword, status, offset, size);
        long total = knowledgeMapper.countList(categoryId, keyword, status);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public Map<String, Object> detail(Long id, Long userId) {
        Knowledge knowledge = knowledgeMapper.selectById(id);
        if (knowledge == null) {
            throw new BusinessException("文章不存在");
        }
        knowledgeMapper.incrementView(id);
        // 采集浏览行为：作为推荐 P 信号（偏好匹配）的输入
        if (userId != null) {
            try {
                viewMapper.insert(userId, id);
            } catch (Exception ignored) {
                // 浏览行为采集失败不影响文章阅读主流程
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("knowledge", knowledge);
        result.put("favorited", userId != null && favoriteMapper.countByUserAndKnowledge(userId, id) > 0);
        return result;
    }

    @Override
    public List<Map<String, Object>> myViews(Long userId, int limit) {
        return viewMapper.selectMyViews(userId, limit);
    }

    @Override
    public void favorite(Long userId, Long knowledgeId) {
        Knowledge knowledge = knowledgeMapper.selectById(knowledgeId);
        if (knowledge == null) {
            throw new BusinessException("文章不存在");
        }
        KnowledgeFavorite favorite = new KnowledgeFavorite();
        favorite.setUserId(userId);
        favorite.setKnowledgeId(knowledgeId);
        favoriteMapper.insert(favorite);
    }

    @Override
    public void unfavorite(Long userId, Long knowledgeId) {
        favoriteMapper.deleteByUserAndKnowledge(userId, knowledgeId);
    }

    @Override
    public boolean isFavorited(Long userId, Long knowledgeId) {
        return favoriteMapper.countByUserAndKnowledge(userId, knowledgeId) > 0;
    }

    @Override
    public List<Knowledge> myFavorites(Long userId) {
        return favoriteMapper.selectFavoriteKnowledge(userId);
    }

    @Override
    public void create(Knowledge knowledge) {
        if (knowledge.getStatus() == null) {
            knowledge.setStatus(1);
        }
        if (knowledge.getViewCount() == null) {
            knowledge.setViewCount(0);
        }
        knowledgeMapper.insert(knowledge);
        logService.add(null, "发布知识", "发布文章：" + knowledge.getTitle(), null);
    }

    @Override
    public void update(Knowledge knowledge) {
        knowledgeMapper.update(knowledge);
    }

    @Override
    public void delete(Long id) {
        knowledgeMapper.deleteById(id);
        logService.add(null, "删除知识", "删除文章ID=" + id, null);
    }

    @Override
    public void createCategory(KnowledgeCategory category) {
        if (category.getSort() == null) {
            category.setSort(0);
        }
        categoryMapper.insert(category);
        logService.add(null, "新增知识分类", "分类名：" + category.getName(), null);
    }

    @Override
    public void updateCategory(KnowledgeCategory category) {
        KnowledgeCategory exist = categoryMapper.selectById(category.getId());
        if (exist == null) {
            throw new BusinessException("分类不存在");
        }
        categoryMapper.update(category);
    }

    @Override
    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
        logService.add(null, "删除知识分类", "删除分类ID=" + id, null);
    }
}
