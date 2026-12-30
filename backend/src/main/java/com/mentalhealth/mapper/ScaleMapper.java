package com.mentalhealth.mapper;

import com.mentalhealth.entity.Scale;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ScaleMapper Mapper 接口
 */
@Mapper
public interface ScaleMapper {


    Scale selectById(Long id);

    List<Scale> selectList(@Param("type") Integer type, @Param("status") Integer status);

    List<Scale> selectAll();

    int insert(Scale scale);

    int update(Scale scale);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(Long id);

    long countAll();
}
