package com.mentalhealth.mapper;

import com.mentalhealth.entity.ToolUseRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工具使用记录 Mapper
 */
@Mapper
public interface ToolUseRecordMapper {

    int insert(ToolUseRecord record);

    List<ToolUseRecord> selectByUser(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    long countByUser(@Param("userId") Long userId);
}
