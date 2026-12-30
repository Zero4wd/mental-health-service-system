package com.mentalhealth.mapper;

import com.mentalhealth.entity.SysPermission;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SysPermissionMapper Mapper 接口
 */
@Mapper
public interface SysPermissionMapper {


    List<SysPermission> selectAll();

    List<SysPermission> selectByRoleId(Long roleId);
}
