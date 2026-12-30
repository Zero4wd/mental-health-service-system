package com.mentalhealth.service.impl;

import com.mentalhealth.entity.AssessmentRecord;
import com.mentalhealth.entity.Knowledge;
import com.mentalhealth.entity.MoodCheckin;
import com.mentalhealth.entity.Recommendation;
import com.mentalhealth.entity.SelfHelpTool;
import com.mentalhealth.mapper.AssessmentRecordMapper;
import com.mentalhealth.mapper.KnowledgeMapper;
import com.mentalhealth.mapper.MoodCheckinMapper;
import com.mentalhealth.mapper.RecommendationMapper;
import com.mentalhealth.mapper.SelfHelpToolMapper;
import com.mentalhealth.mapper.SysConfigMapper;
import com.mentalhealth.mapper.KnowledgeViewMapper;
import com.mentalhealth.entity.SysConfig;
import com.mentalhealth.service.RecommendService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 个性化推荐服务实现
 * 规则加权公式：R = w1*E + w2*S + w3*T + w4*P
 * E=测评风险信号，S=情绪状态信号，T=自助参与信号
 * P=偏好匹配信号（0.5×情绪标签命中 + 0.5×浏览行为命中）
 * 四项权重来源于系统配置表 sys_config（recommend.w1~w4），管理员可在管理端调整；
 * 配置缺失或非法时回退到内置默认值 0.3/0.3/0.2/0.2。
 */
@Service
public class RecommendServiceImpl implements RecommendService {

    /** 内置默认权重（配置不可用时回退） */
    private static final double DEFAULT_W1 = 0.3;
    private static final double DEFAULT_W2 = 0.3;
    private static final double DEFAULT_W3 = 0.2;
    private static final double DEFAULT_W4 = 0.2;

    /** P 信号内部权重：情绪标签命中 与 浏览行为命中 的占比 */
    private static final double P_TAG_WEIGHT = 0.5;
    private static final double P_VIEW_WEIGHT = 0.5;

    /** 参与浏览偏好计算的最近浏览样本数 */
    private static final int VIEW_SAMPLE_SIZE = 10;

    private final AssessmentRecordMapper recordMapper;
    private final MoodCheckinMapper moodMapper;
    private final KnowledgeMapper knowledgeMapper;
    private final SelfHelpToolMapper toolMapper;
    private final RecommendationMapper recommendationMapper;
    private final SysConfigMapper sysConfigMapper;
    private final KnowledgeViewMapper viewMapper;

    public RecommendServiceImpl(AssessmentRecordMapper recordMapper, MoodCheckinMapper moodMapper,
                                KnowledgeMapper knowledgeMapper, SelfHelpToolMapper toolMapper,
                                RecommendationMapper recommendationMapper, SysConfigMapper sysConfigMapper,
                                KnowledgeViewMapper viewMapper) {
        this.recordMapper = recordMapper;
        this.moodMapper = moodMapper;
        this.knowledgeMapper = knowledgeMapper;
        this.toolMapper = toolMapper;
        this.recommendationMapper = recommendationMapper;
        this.sysConfigMapper = sysConfigMapper;
        this.viewMapper = viewMapper;
    }

    /**
     * 读取推荐权重（管理端可配置）
     * 返回顺序为 w1=测评风险E、w2=情绪状态S、w3=自助参与T、w4=偏好匹配P
     */
    private double[] loadWeights() {
        return new double[]{
                readWeight("recommend.w1", DEFAULT_W1),
                readWeight("recommend.w2", DEFAULT_W2),
                readWeight("recommend.w3", DEFAULT_W3),
                readWeight("recommend.w4", DEFAULT_W4)
        };
    }

    /** 读取单个权重，非法或缺失时回退默认值 */
    private double readWeight(String key, double defaultValue) {
        try {
            SysConfig config = sysConfigMapper.selectByKey(key);
            if (config == null || config.getConfigValue() == null || config.getConfigValue().isBlank()) {
                return defaultValue;
            }
            double value = Double.parseDouble(config.getConfigValue().trim());
            if (value < 0 || value > 1) {
                return defaultValue;
            }
            return value;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Recommendation> generate(Long userId) {
        // E 信号：最近测评风险层级 Level1-4
        AssessmentRecord latest = recordMapper.selectLatestByUser(userId);
        int risk = latest != null ? latest.getRiskLevel() : 2;
        double e = (risk - 1) / 3.0;

        // S 信号：近7天心情均值（数值越大情绪越好，越低越需要干预）
        LocalDate now = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<MoodCheckin> moods = moodMapper.selectByDateRange(userId, now.minusDays(6).format(fmt), now.format(fmt));
        double avgMood = moods.stream().mapToInt(MoodCheckin::getMood).average().orElse(3);
        double s = (5 - avgMood) / 4.0;

        // T 信号：近7天打卡频率 + 压力水平
        double stress = moods.stream().filter(m -> m.getStressLevel() != null)
                .mapToInt(MoodCheckin::getStressLevel).average().orElse(2);
        double freq = Math.min(1.0, moods.size() / 7.0);
        double t = freq * 0.5 + (stress - 1) / 4.0 * 0.5;

        // P 信号：用户情绪标签偏好
        Set<String> prefTags = new HashSet<>();
        for (MoodCheckin m : moods) {
            if (m.getEmotionTags() != null) {
                for (String tag : m.getEmotionTags().split(",")) {
                    if (!tag.trim().isEmpty()) {
                        prefTags.add(tag.trim());
                    }
                }
            }
        }

        // 浏览行为偏好：最近 N 次浏览过的文章标签集合（逐篇保留，用于计算命中率）
        List<Set<String>> viewedTagSets = new ArrayList<>();
        try {
            for (String tags : viewMapper.selectRecentViewTags(userId, VIEW_SAMPLE_SIZE)) {
                Set<String> set = new HashSet<>();
                if (tags != null) {
                    for (String tag : tags.split(",")) {
                        if (!tag.trim().isEmpty()) {
                            set.add(tag.trim());
                        }
                    }
                }
                if (!set.isEmpty()) {
                    viewedTagSets.add(set);
                }
            }
        } catch (Exception ignored) {
            // 浏览行为数据缺失时退化为纯标签匹配
        }

        // 清空旧推荐
        recommendationMapper.deleteByUser(userId);
        List<Recommendation> result = new ArrayList<>();

        // 权重（管理端可配置，缺失时回退默认值）
        double[] w = loadWeights();

        // 知识推荐：计算每条文章 R 值并排序取 Top5
        List<Knowledge> knowledgeList = knowledgeMapper.selectList(null, null, 1, 0, 1000);
        List<double[]> scored = new ArrayList<>();
        for (Knowledge k : knowledgeList) {
            // P 信号 = 0.5 × 情绪标签命中 + 0.5 × 浏览行为命中
            double p = P_TAG_WEIGHT * matchTags(k.getTags(), prefTags)
                    + P_VIEW_WEIGHT * matchViewRatio(k.getTags(), viewedTagSets);
            double r = w[0] * e + w[1] * s + w[2] * t + w[3] * p;
            scored.add(new double[]{r, k.getId()});
        }
        scored.sort((a, b) -> Double.compare(b[0], a[0]));
        int kCount = 0;
        for (double[] item : scored) {
            if (kCount >= 5) {
                break;
            }
            Recommendation rec = new Recommendation();
            rec.setUserId(userId);
            rec.setResourceType(1);
            rec.setResourceId((long) item[1]);
            rec.setReason("基于您的测评风险、近期情绪状态与浏览偏好，为您推荐以下心理知识");
            recommendationMapper.insert(rec);
            result.add(rec);
            kCount++;
        }

        // 工具推荐：按类型覆盖减压/放松
        List<SelfHelpTool> tools = toolMapper.selectAll();
        tools.sort(Comparator.comparingInt(SelfHelpTool::getType));
        int tCount = 0;
        for (SelfHelpTool tool : tools) {
            if (tCount >= 2) {
                break;
            }
            if (tool.getStatus() != null && tool.getStatus() == 0) {
                continue;
            }
            Recommendation rec = new Recommendation();
            rec.setUserId(userId);
            rec.setResourceType(2);
            rec.setResourceId(tool.getId());
            rec.setReason("结合您的压力水平，推荐以下自助放松工具");
            recommendationMapper.insert(rec);
            result.add(rec);
            tCount++;
        }
        return result;
    }

    private double matchTags(String tags, Set<String> prefTags) {
        if (tags == null || prefTags.isEmpty()) {
            return 0;
        }
        int hit = 0;
        for (String tag : tags.split(",")) {
            if (prefTags.contains(tag.trim())) {
                hit++;
            }
        }
        return Math.min(1.0, hit);
    }

    /**
     * 浏览行为命中度：最近浏览过的文章中，标签与候选文章重合的比例
     * 例：最近 10 篇浏览记录中有 3 篇与候选文章标签重叠 → 0.3
     */
    private double matchViewRatio(String tags, List<Set<String>> viewedTagSets) {
        if (tags == null || viewedTagSets.isEmpty()) {
            return 0;
        }
        Set<String> candidate = new HashSet<>();
        for (String tag : tags.split(",")) {
            if (!tag.trim().isEmpty()) {
                candidate.add(tag.trim());
            }
        }
        if (candidate.isEmpty()) {
            return 0;
        }
        int hit = 0;
        for (Set<String> viewed : viewedTagSets) {
            for (String tag : candidate) {
                if (viewed.contains(tag)) {
                    hit++;
                    break;
                }
            }
        }
        return (double) hit / viewedTagSets.size();
    }

    @Override
    public List<Recommendation> myRecommendations(Long userId) {
        List<Recommendation> list = recommendationMapper.selectByUser(userId);
        for (Recommendation r : list) {
            enrich(r);
        }
        return list;
    }

    private void enrich(Recommendation r) {
        if (r.getResourceType() == 1) {
            Knowledge k = knowledgeMapper.selectById(r.getResourceId());
            if (k != null) {
                r.setReason(r.getReason() + "：《" + k.getTitle() + "》");
            }
        } else if (r.getResourceType() == 2) {
            SelfHelpTool t = toolMapper.selectById(r.getResourceId());
            if (t != null) {
                r.setReason(r.getReason() + "：《" + t.getName() + "》");
            }
        }
    }
}
