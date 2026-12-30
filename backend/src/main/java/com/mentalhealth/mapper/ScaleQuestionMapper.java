package com.mentalhealth.mapper;

import com.mentalhealth.entity.ScaleQuestion;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ScaleQuestionMapper Mapper 接口
 */
@Mapper
public interface ScaleQuestionMapper {


    List<ScaleQuestion> selectByScaleId(Long scaleId);

    ScaleQuestion selectById(Long id);

    int insert(ScaleQuestion question);

    int insertBatch(List<ScaleQuestion> questions);

    int deleteByScaleId(Long scaleId);
}
