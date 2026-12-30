package com.mentalhealth.mapper;

import com.mentalhealth.entity.SystemLog;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SystemLogMapper Mapper 接口
 */
@Mapper
public interface SystemLogMapper {


    int insert(SystemLog log);

    List<SystemLog> selectAll(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    long countAll(@Param("keyword") String keyword);
}
