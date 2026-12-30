package com.mentalhealth.mapper;

import com.mentalhealth.entity.SelfHelpTool;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SelfHelpToolMapper {
    List<SelfHelpTool> selectList(@Param("type") Integer type);
    List<SelfHelpTool> selectAll();
    SelfHelpTool selectById(Long id);
    int insert(SelfHelpTool tool);
    int update(SelfHelpTool tool);
    int deleteById(Long id);
    long countAll();
    List<SelfHelpTool> selectTopN(@Param("limit") int limit);
}
