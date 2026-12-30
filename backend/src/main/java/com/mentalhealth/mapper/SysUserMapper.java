package com.mentalhealth.mapper;

import com.mentalhealth.entity.SysUser;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * SysUserMapper Mapper 接口
 */
@Mapper
public interface SysUserMapper {


    SysUser selectById(Long id);

    SysUser selectByUsername(String username);

    SysUser selectByPhone(String phone);

    List<SysUser> selectAll(@Param("roleCode") String roleCode, @Param("keyword") String keyword);

    int insert(SysUser user);

    int update(SysUser user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(Long id);

    long countAll();

    long countByRole(@Param("roleCode") String roleCode);

    List<Map<String, Object>> countByDateGroup(@Param("start") String start, @Param("end") String end);
}
