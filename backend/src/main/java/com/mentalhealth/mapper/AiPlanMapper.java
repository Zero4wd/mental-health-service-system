package com.mentalhealth.mapper;

import com.mentalhealth.entity.AiPlan;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AiPlanMapper {
    @Insert("INSERT INTO ai_plan (user_id, risk_level, goal, cycle_days, status) VALUES (#{userId}, #{riskLevel}, #{goal}, #{cycleDays}, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiPlan plan);

    @Select("SELECT * FROM ai_plan WHERE user_id = #{userId}")
    AiPlan findByUserId(Long userId);

    @Select("SELECT * FROM ai_plan WHERE id = #{id}")
    AiPlan findById(Long id);

    @Update("UPDATE ai_plan SET risk_level = #{riskLevel}, goal = #{goal}, cycle_days = #{cycleDays}, status = 0, updated_at = NOW() WHERE id = #{id}")
    int update(AiPlan plan);

    @Update("UPDATE ai_plan SET status = 1, updated_at = NOW() WHERE id = #{id}")
    int complete(Long id);

    @Delete("DELETE FROM ai_plan WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);

    @Update("UPDATE ai_plan SET status = 2, updated_at = NOW() WHERE user_id = #{userId}")
    int archive(Long userId);
}
