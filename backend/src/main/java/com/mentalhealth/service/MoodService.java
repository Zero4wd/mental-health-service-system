package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 心情打卡服务
 */
public interface MoodService {

    void checkin(Long userId, MoodCheckinDTO dto);

    MoodCheckin today(Long userId);

    PageResult<MoodCheckin> history(Long userId, int page, int size);

    /** 近 N 天情绪趋势 */
    List<Map<String, Object>> trend(Long userId, int days);

    /** 按周期(week/month/quarter)聚合情绪均值 */
    List<Map<String, Object>> periodTrend(Long userId, String period, String start, String end);

    /** 周期汇总：打卡次数、均值、最高/最低、日期区间 */
    Map<String, Object> periodSummary(Long userId, String start, String end);
}
