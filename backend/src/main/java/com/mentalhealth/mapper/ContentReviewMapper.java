package com.mentalhealth.mapper;

import com.mentalhealth.entity.ContentReview;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ContentReviewMapper Mapper 接口
 */
@Mapper
public interface ContentReviewMapper {


    int insert(ContentReview review);

    ContentReview selectById(Long id);

    List<ContentReview> selectByStatus(@Param("status") Integer status);

    ContentReview selectByContent(@Param("contentType") Integer contentType, @Param("contentId") Long contentId);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("reviewerId") Long reviewerId,
                     @Param("reviewComment") String reviewComment, @Param("reviewTime") java.time.LocalDateTime reviewTime);
}
