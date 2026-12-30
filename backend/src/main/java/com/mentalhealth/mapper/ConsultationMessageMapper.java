package com.mentalhealth.mapper;

import com.mentalhealth.entity.ConsultationMessage;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ConsultationMessageMapper Mapper 接口
 */
@Mapper
public interface ConsultationMessageMapper {


    int insert(ConsultationMessage message);

    List<ConsultationMessage> selectByConsultationId(Long consultationId);

    /** 按用户查所有留言（档案-AI对话聚合用） */
    List<ConsultationMessage> selectByUser(@Param("userId") Long userId,
                                            @Param("offset") int offset,
                                            @Param("size") int size);

    int updateRead(@Param("id") Long id);

    long countUnread(@Param("userId") Long userId);
}
