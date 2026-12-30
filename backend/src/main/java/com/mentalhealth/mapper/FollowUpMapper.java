package com.mentalhealth.mapper;

import com.mentalhealth.entity.FollowUp;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * FollowUpMapper Mapper 接口
 */
@Mapper
public interface FollowUpMapper {


    int insert(FollowUp followUp);

    FollowUp selectById(Long id);

    List<FollowUp> selectByCounselor(@Param("counselorId") Long counselorId, @Param("status") Integer status,
                                     @Param("offset") int offset, @Param("size") int size);

    long countByCounselor(@Param("counselorId") Long counselorId, @Param("status") Integer status);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    List<FollowUp> selectReminders(@Param("counselorId") Long counselorId,
                                   @Param("inOneDay") String inOneDay,
                                   @Param("overdue") String overdue);
}
