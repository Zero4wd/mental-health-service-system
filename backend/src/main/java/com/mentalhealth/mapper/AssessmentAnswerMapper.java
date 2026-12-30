package com.mentalhealth.mapper;

import com.mentalhealth.entity.AssessmentAnswer;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * AssessmentAnswerMapper Mapper 接口
 */
@Mapper
public interface AssessmentAnswerMapper {


    List<AssessmentAnswer> selectByRecordId(Long recordId);

    int insertBatch(List<AssessmentAnswer> answers);
}
