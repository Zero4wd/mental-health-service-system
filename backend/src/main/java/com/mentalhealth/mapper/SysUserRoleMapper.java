package com.mentalhealth.mapper;

import com.mentalhealth.entity.SysUserRole;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SysUserRoleMapper Mapper 接口
 */
@Mapper
public interface SysUserRoleMapper {


    int insert(SysUserRole userRole);

    int deleteByUserId(Long userId);

    List<String> selectRoleCodesByUserId(Long userId);

    List<Long> selectRoleIdsByUserId(Long userId);
}
