package com.mentalhealth.mapper;

import com.mentalhealth.entity.AiPlanItem;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AiPlanItemMapper {
    @Insert("<script>INSERT INTO ai_plan_item (plan_id, day_num, phase, action, recommend_knowledge_id, recommend_tool_id, is_completed) VALUES <foreach collection='items' item='i' separator=','>(#{i.planId}, #{i.dayNum}, #{i.phase}, #{i.action}, #{i.recommendKnowledgeId}, #{i.recommendToolId}, 0)</foreach></script>")
    void batchInsert(@Param("items") List<AiPlanItem> items);

    @Select("SELECT * FROM ai_plan_item WHERE plan_id = #{planId} ORDER BY day_num ASC")
    List<AiPlanItem> findByPlanId(Long planId);

    @Select("SELECT * FROM ai_plan_item WHERE id = #{id}")
    AiPlanItem findById(Long id);

    @Update("UPDATE ai_plan_item SET is_completed = 1, completed_at = NOW() WHERE id = #{id}")
    int markCompleted(Long id);

    @Delete("DELETE FROM ai_plan_item WHERE plan_id = #{planId}")
    int deleteByPlanId(Long planId);
}
