package com.mentalhealth.mapper;

import com.mentalhealth.entity.AssessmentRecord;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * AssessmentRecordMapper Mapper 接口
 */
@Mapper
public interface AssessmentRecordMapper {


    int insert(AssessmentRecord record);

    AssessmentRecord selectById(Long id);

    List<AssessmentRecord> selectByUser(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    long countByUser(@Param("userId") Long userId);

    AssessmentRecord selectLatestByUser(Long userId);

    long countAll();

    long countByRiskLevel(@Param("riskLevel") Integer riskLevel);

    /** 重点关注学生（riskLevel>=阈值，含用户信息与最新测评时间） */
    List<Map<String, Object>> selectRiskStudents(@Param("riskLevel") Integer riskLevel);

    /** 按量表分组统计使用次数排行 */
    List<Map<String, Object>> countGroupByScale();
}
