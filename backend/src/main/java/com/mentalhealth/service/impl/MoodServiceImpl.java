package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.MoodCheckinDTO;
import com.mentalhealth.entity.MoodCheckin;
import com.mentalhealth.mapper.MoodCheckinMapper;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.MoodService;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 心情打卡服务实现
 */
@Service
public class MoodServiceImpl implements MoodService {

    private final MoodCheckinMapper moodCheckinMapper;
    private final LogService logService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public MoodServiceImpl(MoodCheckinMapper moodCheckinMapper, LogService logService) {
        this.moodCheckinMapper = moodCheckinMapper;
        this.logService = logService;
    }

    @Override
    public void checkin(Long userId, MoodCheckinDTO dto) {
        String today = LocalDate.now().format(FMT);
        MoodCheckin exist = moodCheckinMapper.selectByUserAndDate(userId, today);
        if (exist != null) {
            throw new BusinessException("今天已打卡，请勿重复提交");
        }
        MoodCheckin checkin = new MoodCheckin();
        checkin.setUserId(userId);
        checkin.setMood(dto.getMood());
        checkin.setEmotionTags(dto.getEmotionTags());
        checkin.setStressLevel(dto.getStressLevel());
        checkin.setSleepHours(dto.getSleepHours());
        checkin.setStudyStatus(dto.getStudyStatus());
        checkin.setDescription(dto.getDescription());
        checkin.setCheckinDate(LocalDate.now());
        moodCheckinMapper.insert(checkin);
        logService.add(userId, "心情打卡", "打卡心情值=" + dto.getMood(), null);
    }

    @Override
    public MoodCheckin today(Long userId) {
        String today = LocalDate.now().format(FMT);
        return moodCheckinMapper.selectByUserAndDate(userId, today);
    }

    @Override
    public PageResult<MoodCheckin> history(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<MoodCheckin> list = moodCheckinMapper.selectHistory(userId, offset, size);
        long total = moodCheckinMapper.countHistory(userId);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public List<Map<String, Object>> trend(Long userId, int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1L);
        List<MoodCheckin> list = moodCheckinMapper.selectByDateRange(userId, start.format(FMT), end.format(FMT));
        // 按日期聚合（同一天仅一条，仍做聚合兜底）
        Map<String, List<Integer>> byDate = new LinkedHashMap<>();
        for (MoodCheckin c : list) {
            String d = c.getCheckinDate() == null ? null : c.getCheckinDate().toString();
            if (d == null) continue;
            byDate.computeIfAbsent(d, k -> new ArrayList<>()).add(c.getMood() != null ? c.getMood() : 0);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> e : byDate.entrySet()) {
            List<Integer> moods = e.getValue();
            double avg = moods.stream().mapToInt(Integer::intValue).average().orElse(0);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", e.getKey());
            item.put("mood", Math.round(avg * 10) / 10.0);
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> periodTrend(Long userId, String period, String start, String end) {
        List<MoodCheckin> list = moodCheckinMapper.selectByDateRange(userId, start, end);
        // 按周期分桶：week=ISO周、month=月、quarter=季度
        Map<String, List<Integer>> buckets = new LinkedHashMap<>();
        for (MoodCheckin c : list) {
            LocalDate d = c.getCheckinDate();
            if (d == null) continue;
            String key;
            if ("month".equalsIgnoreCase(period)) {
                key = d.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            } else if ("quarter".equalsIgnoreCase(period)) {
                int q = (d.getMonthValue() - 1) / 3 + 1;
                key = d.getYear() + "-Q" + q;
            } else {
                key = d.getYear() + "-W" + String.format("%02d", d.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear()));
            }
            buckets.computeIfAbsent(key, k -> new ArrayList<>()).add(c.getMood() != null ? c.getMood() : 0);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> e : buckets.entrySet()) {
            List<Integer> moods = e.getValue();
            double avg = moods.stream().mapToInt(Integer::intValue).average().orElse(0);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("period", e.getKey());
            item.put("count", moods.size());
            item.put("mood", Math.round(avg * 10) / 10.0);
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> periodSummary(Long userId, String start, String end) {
        List<MoodCheckin> list = moodCheckinMapper.selectByDateRange(userId, start, end);
        int count = list.size();
        double avg = list.stream().mapToInt(c -> c.getMood() == null ? 0 : c.getMood()).average().orElse(0);
        int max = list.stream().mapToInt(c -> c.getMood() == null ? 0 : c.getMood()).max().orElse(0);
        int min = list.stream().mapToInt(c -> c.getMood() == null ? 0 : c.getMood()).min().orElse(0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("checkinCount", count);
        result.put("avgMood", Math.round(avg * 10) / 10.0);
        result.put("maxMood", max);
        result.put("minMood", min);
        result.put("startDate", start);
        result.put("endDate", end);
        return result;
    }
}
