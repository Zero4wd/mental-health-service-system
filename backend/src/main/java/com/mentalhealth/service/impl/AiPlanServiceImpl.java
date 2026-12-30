package com.mentalhealth.service.impl;

import com.mentalhealth.entity.AiPlan;
import com.mentalhealth.entity.AiPlanItem;
import com.mentalhealth.entity.MoodCheckin;
import com.mentalhealth.entity.AssessmentRecord;
import com.mentalhealth.entity.Knowledge;
import com.mentalhealth.entity.SelfHelpTool;
import com.mentalhealth.mapper.AiPlanMapper;
import com.mentalhealth.mapper.AiPlanItemMapper;
import com.mentalhealth.mapper.MoodCheckinMapper;
import com.mentalhealth.mapper.AssessmentRecordMapper;
import com.mentalhealth.mapper.KnowledgeMapper;
import com.mentalhealth.mapper.SelfHelpToolMapper;
import com.mentalhealth.service.AiGatewayService;
import com.mentalhealth.service.AiPlanService;
import com.mentalhealth.service.ToolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiPlanServiceImpl implements AiPlanService {

    @Autowired
    private AiPlanMapper aiPlanMapper;

    @Autowired
    private AiPlanItemMapper aiPlanItemMapper;

    @Autowired
    private MoodCheckinMapper moodCheckinMapper;

    @Autowired
    private AssessmentRecordMapper assessmentRecordMapper;

    @Autowired
    private KnowledgeMapper knowledgeMapper;

    @Autowired
    private SelfHelpToolMapper selfHelpToolMapper;

    @Autowired
    private AiGatewayService aiGatewayService;

    @Autowired
    private ToolService toolService;

    @Override
    public AiPlan getMyPlan(Long userId) {
        AiPlan plan = aiPlanMapper.findByUserId(userId);
        if (plan == null) return null;
        List<AiPlanItem> items = aiPlanItemMapper.findByPlanId(plan.getId());
        plan.setItems(items);
        return plan;
    }

    @Override
    @Transactional
    public AiPlan generatePlan(Long userId, Integer cycleDays) {
        if (cycleDays == null || cycleDays <= 0) cycleDays = 14;
        AiPlan existing = aiPlanMapper.findByUserId(userId);
        if (existing != null) {
            aiPlanItemMapper.deleteByPlanId(existing.getId());
            aiPlanMapper.deleteByUserId(userId);
        }
        if (aiGatewayService.isEnabled()) {
            return generateWithAI(userId, cycleDays);
        } else {
            return generateWithRules(userId, cycleDays);
        }
    } // end generatePlan

    private AiPlan generateWithAI(Long userId, Integer cycleDays) {
        try {
            String profile = buildProfile(userId);
            String prompt = buildPrompt(userId, cycleDays, profile);
            List<Map<String, String>> history = new ArrayList<>();
            String response = aiGatewayService.chat(profile, history, prompt);
            AiPlan plan = parseAIResponse(userId, cycleDays, response);
            aiPlanMapper.insert(plan);
            if (plan.getItems() != null && !plan.getItems().isEmpty()) {
                for (AiPlanItem item : plan.getItems()) {
                    item.setPlanId(plan.getId());
                }
                aiPlanItemMapper.batchInsert(plan.getItems());
                List<AiPlanItem> savedItems = aiPlanItemMapper.findByPlanId(plan.getId());
                plan.setItems(savedItems);
            }
            return plan;
        } catch (Exception e) {
            e.printStackTrace();
            return generateWithRules(userId, cycleDays);
        }
    }

    private AiPlan parseAIResponse(Long userId, Integer cycleDays, String response) {
        AiPlan plan = new AiPlan();
        plan.setUserId(userId);
        plan.setCycleDays(cycleDays);
        plan.setStatus(0);
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());
        plan.setItems(new ArrayList<>());
        try {
            int js = response.indexOf("{");
            int je = response.lastIndexOf("}");
            if (js < 0 || je <= js) throw new RuntimeException("No JSON found");
            String json = response.substring(js, je + 1);
            int gs = json.indexOf("\"goal\":\"");
            if (gs >= 0) {
                int ge = json.indexOf("\"", gs + 8);
                if (ge > gs + 8) plan.setGoal(json.substring(gs + 8, ge));
            }
            int ia = json.indexOf("\"items\":[");
            if (ia < 0) ia = json.indexOf("\"items\": [");
            if (ia >= 0) {
                int arrStart = json.indexOf("[", ia);
                int depth = 0, itemStart = -1;
                for (int i = arrStart + 1; i < json.length(); i++) {
                    char c = json.charAt(i);
                    if (c == '{') { depth++; if (depth == 1) itemStart = i; }
                    else if (c == '}') {
                        depth--;
                        if (depth == 0 && itemStart >= 0) {
                            String itemJson = json.substring(itemStart, i + 1);
                            AiPlanItem item = parseItem(itemJson);
                            item.setIsCompleted(0);
                            plan.getItems().add(item);
                            itemStart = -1;
                        }
                    } else if (c == ']' && depth == 0) break;
                }
            }
        } catch (Exception e) { }
        if (plan.getItems().isEmpty()) {
            plan.setGoal("自我成长计划");
            for (int i = 1; i <= Math.min(cycleDays, 14); i++) {
                AiPlanItem item = new AiPlanItem();
                item.setDayNum(i);
                item.setPhase(getOrdinalPhase(i));
                item.setAction("完成心情打卡");
                item.setIsCompleted(0);
                plan.getItems().add(item);
            }
        }
        return plan;
    }

    private String getOrdinalPhase(int day) {
        if (day <= 3) return "第一阶段";
        if (day <= 7) return "第二阶段";
        if (day <= 10) return "第三阶段";
        return "第四阶段";
    }

    private AiPlanItem parseItem(String itemJson) {
        AiPlanItem item = new AiPlanItem();
        item.setDayNum(extractInt(itemJson, "dayNum"));
        item.setPhase(extractStr(itemJson, "phase", "title"));
        item.setAction(extractStr(itemJson, "action", "description"));
        return item;
    }

    private int extractInt(String s, String key) {
        int ki = s.indexOf(key);
        if (ki < 0) return 0;
        for (int i = ki + key.length(); i < Math.min(ki + 30, s.length()); i++) {
            if (Character.isDigit(s.charAt(i))) {
                int j = i;
                while (j < s.length() && (Character.isDigit(s.charAt(j)) || s.charAt(j) == '.')) j++;
                try { return (int) Double.parseDouble(s.substring(i, j)); } catch (Exception e) {}
                break;
            }
        }
        return 0;
    }

    private String extractStr(String s, String key1, String key2) {
        for (String key : new String[]{key1, key2}) {
            int ki = s.indexOf("\"" + key + "\":\"");
            if (ki < 0) continue;
            int start = ki + key.length() + 4;
            int end = s.indexOf("\"", start);
            if (end > start) return s.substring(start, end);
        }
        return "";
    }

    private String buildProfile(Long userId) {
        StringBuilder sb = new StringBuilder();
        MoodCheckin mood = moodCheckinMapper.selectLatestByUserId(userId);
        if (mood != null) {
            sb.append("Mood: ").append(mood.getMood()).append(", stress: ").append(mood.getStressLevel())
              .append(", emotionTags: ").append(mood.getEmotionTags() != null ? mood.getEmotionTags() : "none").append("\n");
        }
        AssessmentRecord ar = assessmentRecordMapper.selectLatestByUser(userId);
        if (ar != null) {
            sb.append("Assessment: risk=").append(ar.getRiskLevel()).append(", score=").append(ar.getTotalScore()).append("\n");
        }
        List<Knowledge> kList = knowledgeMapper.selectTopN(3);
        if (kList != null && !kList.isEmpty()) {
            sb.append("Knowledge: ").append(kList.stream().map(Knowledge::getTitle).collect(Collectors.joining(", "))).append("\n");
        }
        List<SelfHelpTool> tList = selfHelpToolMapper.selectTopN(3);
        if (tList != null && !tList.isEmpty()) {
            sb.append("Tools: ").append(tList.stream().map(SelfHelpTool::getName).collect(Collectors.joining(", "))).append("\n");
        }
        return sb.toString();
    }

    private String buildPrompt(Long userId, Integer cycleDays, String profile) {
        return "Based on the user profile, generate a personalized mental health growth plan in valid JSON format:\n" +
            profile + "\n" +
            "Cycle: " + cycleDays + " days. Return ONLY JSON with these exact keys: " +
            "{\"goal\":\"text\",\"items\":[{\"dayNum\":1,\"phase\":\"text\",\"action\":\"text\"}]}. " +
            "Use keys: dayNum (int), phase (string), action (string). Max " + cycleDays + " items.";
    }

    private AiPlan generateWithRules(Long userId, Integer cycleDays) {
        AiPlan plan = new AiPlan();
        plan.setUserId(userId);
        plan.setCycleDays(cycleDays);
        plan.setStatus(0);
        plan.setGoal("基于情绪调查的成长计划");
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());
        plan.setItems(new ArrayList<>());
        for (int i = 1; i <= cycleDays; i++) {
            AiPlanItem item = new AiPlanItem();
            item.setDayNum(i);
            item.setIsCompleted(0);
            item.setPhase(getOrdinalPhase(i));
            if (i <= 3) {
                item.setAction("完成心情打卡");
            } else if (i <= 7) {
                item.setAction("完成放松训练");
            } else if (i <= 10) {
                item.setAction("学习心理常识");
            } else {
                item.setAction("回顾成长进展");
            }
            plan.getItems().add(item);
        }
        aiPlanMapper.insert(plan);
        for (AiPlanItem item : plan.getItems()) {
            item.setPlanId(plan.getId());
        }
        aiPlanItemMapper.batchInsert(plan.getItems());
        List<AiPlanItem> savedItems = aiPlanItemMapper.findByPlanId(plan.getId());
        plan.setItems(savedItems);
        return plan;
    }

    @Override
    @Transactional
    public AiPlanItem completeItem(Long userId, Long itemId) {
        AiPlanItem item = aiPlanItemMapper.findById(itemId);
        if (item == null) return null;
        AiPlan plan = aiPlanMapper.findByUserId(userId);
        if (plan == null || !plan.getId().equals(item.getPlanId())) return null;
        aiPlanItemMapper.markCompleted(itemId);
        item.setIsCompleted(1);
        item.setCompletedAt(LocalDateTime.now());
        return item;
    }

    @Override
    @Transactional
    public void recordItemCompletion(Long userId, Long itemId) {
        AiPlanItem item = aiPlanItemMapper.findById(itemId);
        if (item != null) {
            AiPlan plan = aiPlanMapper.findByUserId(userId);
            if (plan != null && plan.getId().equals(item.getPlanId())) {
                aiPlanItemMapper.markCompleted(itemId);
            }
        }
    }
}
