package com.mentalhealth.mapper;

import com.mentalhealth.entity.ConsultationRecord;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ConsultationRecordMapper Mapper 接口
 */
@Mapper
public interface ConsultationRecordMapper {


    int insert(ConsultationRecord record);

    ConsultationRecord selectById(Long id);

    List<ConsultationRecord> selectByAppointmentId(Long appointmentId);

    List<ConsultationRecord> selectByUser(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    long countByUser(@Param("userId") Long userId);

    List<ConsultationRecord> selectByCounselor(@Param("counselorId") Long counselorId, @Param("offset") int offset, @Param("size") int size);

    long countByCounselor(@Param("counselorId") Long counselorId);

    long countAll();
}
