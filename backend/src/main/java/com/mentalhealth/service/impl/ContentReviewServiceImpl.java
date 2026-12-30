package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.entity.ContentReview;
import com.mentalhealth.mapper.ContentReviewMapper;
import com.mentalhealth.service.ContentReviewService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 内容审核服务实现
 */
@Service
public class ContentReviewServiceImpl implements ContentReviewService {

    private final ContentReviewMapper reviewMapper;
    private final LogService logService;

    public ContentReviewServiceImpl(ContentReviewMapper reviewMapper, LogService logService) {
        this.reviewMapper = reviewMapper;
        this.logService = logService;
    }

    @Override
    public List<ContentReview> list(Integer status) {
        return reviewMapper.selectByStatus(status);
    }

    @Override
    public void review(Long reviewerId, Long id, Integer status, String comment) {
        ContentReview review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException("审核记录不存在");
        }
        if (status != 1 && status != 2) {
            throw new BusinessException("非法审核状态");
        }
        review.setStatus(status);
        review.setReviewerId(reviewerId);
        review.setReviewComment(comment);
        review.setReviewTime(LocalDateTime.now());
        reviewMapper.updateStatus(review.getId(), review.getStatus(), review.getReviewerId(),
                review.getReviewComment(), review.getReviewTime());
        logService.add(reviewerId, "内容审核", "审核记录ID=" + id + " 结果=" + status, null);
    }
}
