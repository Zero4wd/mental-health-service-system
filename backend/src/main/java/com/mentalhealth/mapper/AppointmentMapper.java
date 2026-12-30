package com.mentalhealth.mapper;

import com.mentalhealth.entity.Appointment;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * AppointmentMapper Mapper 接口
 */
@Mapper
public interface AppointmentMapper {


    int insert(Appointment appointment);

    Appointment selectById(Long id);

    List<Appointment> selectByUser(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    long countByUser(@Param("userId") Long userId);

    List<Appointment> selectByCounselor(@Param("counselorId") Long counselorId, @Param("status") Integer status,
                                        @Param("offset") int offset, @Param("size") int size);

    long countByCounselor(@Param("counselorId") Long counselorId, @Param("status") Integer status);

    long countAll(@Param("status") Integer status);

    List<Appointment> selectAll(@Param("status") Integer status, @Param("offset") int offset, @Param("size") int size);

    List<Appointment> selectAllByCounselor(@Param("counselorId") Long counselorId);

    long countDistinctStudentsByCounselor(@Param("counselorId") Long counselorId);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("cancelReason") String cancelReason);

    int update(Appointment appointment);

    int deleteById(Long id);

    List<Appointment> selectTodayByCounselor(@Param("counselorId") Long counselorId,
                                             @Param("start") String start, @Param("end") String end);
}
