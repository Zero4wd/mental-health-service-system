package com.mentalhealth.mapper;

import com.mentalhealth.entity.MoodCheckin;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * MoodCheckinMapper Mapper 接口
 */
@Mapper
public interface MoodCheckinMapper {


    int insert(MoodCheckin checkin);

    MoodCheckin selectByUserAndDate(@Param("userId") Long userId, @Param("checkinDate") String checkinDate);

    List<MoodCheckin> selectHistory(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    long countHistory(@Param("userId") Long userId);

    List<MoodCheckin> selectByDateRange(@Param("userId") Long userId, @Param("start") String start, @Param("end") String end);

    long countAll();

    long countToday(@Param("date") String date);

    /** 按用户ID取最近N条打卡记录（AiPlanService用） */
    List<MoodCheckin> selectRecentByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    /** 取用户最近一条打卡记录 */
    MoodCheckin selectLatestByUserId(@Param("userId") Long userId);
}
