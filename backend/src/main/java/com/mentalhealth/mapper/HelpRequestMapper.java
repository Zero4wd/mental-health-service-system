package com.mentalhealth.mapper;

import com.mentalhealth.entity.HelpRequest;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * HelpRequestMapper Mapper 接口
 */
@Mapper
public interface HelpRequestMapper {


    int insert(HelpRequest request);

    List<HelpRequest> selectByUser(Long userId);

    List<HelpRequest> selectAll(@Param("status") Integer status, @Param("offset") int offset, @Param("size") int size);

    long countAll(@Param("status") Integer status);

    HelpRequest selectById(Long id);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("handlerId") Long handlerId);
}
