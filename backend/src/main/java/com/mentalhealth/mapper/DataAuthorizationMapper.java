package com.mentalhealth.mapper;

import com.mentalhealth.entity.DataAuthorization;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * DataAuthorizationMapper Mapper 接口
 */
@Mapper
public interface DataAuthorizationMapper {


    DataAuthorization selectByUserAndCounselor(@Param("userId") Long userId, @Param("counselorId") Long counselorId,
                                               @Param("dataType") Integer dataType);

    int upsert(DataAuthorization authorization);

    List<DataAuthorization> selectByUser(Long userId);

    List<Long> selectAuthorizedUserIds(Long counselorId);

    List<DataAuthorization> selectByCounselor(Long counselorId);
}
