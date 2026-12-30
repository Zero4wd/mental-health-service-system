package com.mentalhealth.mapper;

import com.mentalhealth.entity.SysConfig;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SysConfigMapper Mapper 接口
 */
@Mapper
public interface SysConfigMapper {


    List<SysConfig> selectAll();

    SysConfig selectByKey(String configKey);

    int insert(SysConfig config);

    int updateByKey(SysConfig config);

    int deleteByKey(String configKey);
}
