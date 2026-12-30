package com.mentalhealth.mapper;

import com.mentalhealth.entity.SysRole;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SysRoleMapper Mapper 接口
 */
@Mapper
public interface SysRoleMapper {


    SysRole selectById(Long id);

    SysRole selectByCode(String code);

    List<SysRole> selectAll();
}
