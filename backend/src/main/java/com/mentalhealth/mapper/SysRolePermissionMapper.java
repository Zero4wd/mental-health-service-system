package com.mentalhealth.mapper;

import com.mentalhealth.entity.SysRolePermission;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SysRolePermissionMapper Mapper 接口
 */
@Mapper
public interface SysRolePermissionMapper {


    int insert(SysRolePermission rolePermission);

    int deleteByRoleId(Long roleId);
}
