package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.AdminUserUpdateDTO;
import com.mentalhealth.dto.ScaleCreateDTO;
import com.mentalhealth.dto.SysUserCreateDTO;
import com.mentalhealth.entity.Appointment;
import com.mentalhealth.entity.ContentReview;
import com.mentalhealth.entity.Knowledge;
import com.mentalhealth.entity.KnowledgeCategory;
import com.mentalhealth.entity.Scale;
import com.mentalhealth.entity.ScaleQuestion;
import com.mentalhealth.entity.SelfHelpTool;
import com.mentalhealth.entity.SysConfig;
import com.mentalhealth.entity.SysPermission;
import com.mentalhealth.entity.SysRole;
import com.mentalhealth.entity.SysUser;
import com.mentalhealth.entity.SystemLog;
import com.mentalhealth.mapper.SysUserMapper;
import com.mentalhealth.service.AdminService;
import com.mentalhealth.service.AiGatewayService;
import com.mentalhealth.service.AppointmentService;
import com.mentalhealth.service.ContentReviewService;
import com.mentalhealth.service.KnowledgeService;
import com.mentalhealth.service.LogService;
import com.mentalhealth.service.ScaleService;
import com.mentalhealth.service.SysConfigService;
import com.mentalhealth.service.ToolService;
import com.mentalhealth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员端
 */
@RestController
@RequestMapping("/api/admin")
@RoleRequired("ADMIN")
public class AdminController {

    private final UserService userService;
    private final AdminService adminService;
    private final ScaleService scaleService;
    private final KnowledgeService knowledgeService;
    private final ToolService toolService;
    private final ContentReviewService contentReviewService;
    private final SysConfigService sysConfigService;
    private final LogService logService;
    private final SysUserMapper sysUserMapper;
    private final AppointmentService appointmentService;
    private final AiGatewayService aiGatewayService;

    public AdminController(UserService userService, AdminService adminService, ScaleService scaleService,
                           KnowledgeService knowledgeService, ToolService toolService,
                           ContentReviewService contentReviewService, SysConfigService sysConfigService,
                           LogService logService, SysUserMapper sysUserMapper,
                           AppointmentService appointmentService, AiGatewayService aiGatewayService) {
        this.userService = userService;
        this.adminService = adminService;
        this.scaleService = scaleService;
        this.knowledgeService = knowledgeService;
        this.toolService = toolService;
        this.contentReviewService = contentReviewService;
        this.sysConfigService = sysConfigService;
        this.logService = logService;
        this.sysUserMapper = sysUserMapper;
        this.appointmentService = appointmentService;
        this.aiGatewayService = aiGatewayService;
    }

    // ---------- 统计 ----------

    /** 服务统计总览 */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.success(adminService.statistics());
    }

    /** 新增用户趋势 */
    @GetMapping("/statistics/user-trend")
    public Result<List<Map<String, Object>>> userTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(adminService.userTrend(days));
    }

    // ---------- 用户管理 ----------

    /** 用户列表 */
    @GetMapping("/users")
    public Result<List<SysUser>> users(@RequestParam(required = false) String roleCode,
                                       @RequestParam(required = false) String keyword) {
        return Result.success(userService.listUsers(roleCode, keyword));
    }

    /** 创建用户 */
    @PostMapping("/users")
    public Result<Void> createUser(@Valid @RequestBody SysUserCreateDTO dto) {
        userService.createUser(dto);
        return Result.success();
    }

    /** 启停用账号 */
    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        sysUserMapper.updateStatus(id, status);
        return Result.success();
    }

    /** 删除用户 */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        sysUserMapper.deleteById(id);
        return Result.success();
    }

    // ---------- 角色权限 ----------

    /** 角色列表 */
    @GetMapping("/roles")
    public Result<List<SysRole>> roles() {
        return Result.success(adminService.roles());
    }

    /** 角色权限 */
    @GetMapping("/roles/{id}/permissions")
    public Result<List<SysPermission>> rolePermissions(@PathVariable Long id) {
        return Result.success(adminService.permissions(id));
    }

    /** 分配权限 */
    @PutMapping("/roles/{id}/permissions")
    public Result<Void> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        adminService.assignPermissions(id, permissionIds);
        return Result.success();
    }

    // ---------- 量表管理 ----------

    /** 新增量表（含题目） */
    @PostMapping("/scales")
    public Result<Void> createScale(@Valid @RequestBody ScaleCreateDTO dto) {
        scaleService.create(dto.getScale(), dto.getQuestions());
        return Result.success();
    }

    /** 更新量表 */
    @PutMapping("/scales")
    public Result<Void> updateScale(@RequestBody Scale scale) {
        scaleService.update(scale);
        return Result.success();
    }

    /** 删除量表 */
    @DeleteMapping("/scales/{id}")
    public Result<Void> deleteScale(@PathVariable Long id) {
        scaleService.delete(id);
        return Result.success();
    }

    /** 量表上下架 */
    @PutMapping("/scales/{id}/status")
    public Result<Void> scaleStatus(@PathVariable Long id, @RequestParam Integer status) {
        scaleService.updateStatus(id, status);
        return Result.success();
    }

    // ---------- 知识管理 ----------

    /** 知识文章列表（管理端，支持分类 / 状态 / 关键词筛选与分页） */
    @GetMapping("/knowledge")
    public Result<PageResult<Knowledge>> knowledgeList(@RequestParam(required = false) Long categoryId,
                                                       @RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) Integer status,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        return Result.success(knowledgeService.list(categoryId, keyword, status, page, size));
    }

    /** 知识库统计（总数 / 发布 / 草稿 / 浏览量 / 分类分布） */
    @GetMapping("/knowledge/stats")
    public Result<Map<String, Object>> knowledgeStats() {
        return Result.success(knowledgeService.adminStats());
    }

    /** 新增文章 */
    @PostMapping("/knowledge")
    public Result<Void> createKnowledge(@RequestBody Knowledge knowledge) {
        knowledgeService.create(knowledge);
        return Result.success();
    }

    /** 更新文章 */
    @PutMapping("/knowledge")
    public Result<Void> updateKnowledge(@RequestBody Knowledge knowledge) {
        knowledgeService.update(knowledge);
        return Result.success();
    }

    /** 删除文章 */
    @DeleteMapping("/knowledge/{id}")
    public Result<Void> deleteKnowledge(@PathVariable Long id) {
        knowledgeService.delete(id);
        return Result.success();
    }

    /** 知识分类（辅助） */
    @GetMapping("/knowledge/categories")
    public Result<List<KnowledgeCategory>> categories() {
        return Result.success(knowledgeService.categories());
    }

    // ---------- 工具管理 ----------

    /** 新增工具 */
    @PostMapping("/tools")
    public Result<Void> createTool(@RequestBody SelfHelpTool tool) {
        toolService.create(tool);
        return Result.success();
    }

    /** 更新工具 */
    @PutMapping("/tools")
    public Result<Void> updateTool(@RequestBody SelfHelpTool tool) {
        toolService.update(tool);
        return Result.success();
    }

    /** 删除工具 */
    @DeleteMapping("/tools/{id}")
    public Result<Void> deleteTool(@PathVariable Long id) {
        toolService.delete(id);
        return Result.success();
    }

    // ---------- 内容审核 ----------

    /** 审核列表 */
    @GetMapping("/reviews")
    public Result<List<ContentReview>> reviews(@RequestParam(required = false) Integer status) {
        return Result.success(contentReviewService.list(status));
    }

    /** 审核处理 */
    @PostMapping("/reviews/{id}/review")
    public Result<Void> review(@PathVariable Long id, @RequestParam Integer status,
                               @RequestParam(required = false) String comment) {
        contentReviewService.review(AuthContext.getUserId(), id, status, comment);
        return Result.success();
    }

    // ---------- 系统配置 ----------

    /** 配置列表 */
    @GetMapping("/configs")
    public Result<List<SysConfig>> configs() {
        return Result.success(sysConfigService.list());
    }

    /** 新增/更新配置 */
    @PostMapping("/configs")
    public Result<Void> setConfig(@RequestBody SysConfig config) {
        sysConfigService.set(config);
        return Result.success();
    }

    /** 删除配置 */
    @DeleteMapping("/configs/{key}")
    public Result<Void> deleteConfig(@PathVariable String key) {
        sysConfigService.delete(key);
        return Result.success();
    }

    // ---------- 系统日志 ----------

    /** 日志列表 */
    @GetMapping("/logs")
    public Result<PageResult<SystemLog>> logs(@RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.success(logService.list(keyword, page, size));
    }

    // ---------- 心理服务人员管理 ----------

    /** 心理服务人员列表 */
    @GetMapping("/counselors")
    public Result<List<SysUser>> counselors(@RequestParam(required = false) String keyword) {
        return Result.success(userService.listUsers("COUNSELOR", keyword));
    }

    /** 新增心理服务人员 */
    @PostMapping("/counselors")
    public Result<Void> createCounselor(@Valid @RequestBody SysUserCreateDTO dto) {
        dto.setRoleCode("COUNSELOR");
        userService.createUser(dto);
        return Result.success();
    }

    /** 修改心理服务人员 */
    @PutMapping("/counselors/{id}")
    public Result<Void> updateCounselor(@PathVariable Long id, @RequestBody AdminUserUpdateDTO dto) {
        SysUser user = new SysUser();
        user.setNickname(dto.getNickname());
        user.setRealName(dto.getRealName());
        user.setGender(dto.getGender());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setCollege(dto.getCollege());
        user.setGrade(dto.getGrade());
        user.setStudentNo(dto.getStudentNo());
        user.setStatus(dto.getStatus());
        userService.updateUserByAdmin(id, user);
        return Result.success();
    }

    /** 删除心理服务人员 */
    @DeleteMapping("/counselors/{id}")
    public Result<Void> deleteCounselor(@PathVariable Long id) {
        sysUserMapper.deleteById(id);
        return Result.success();
    }

    /** 修改用户信息 */
    @PutMapping("/users/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody AdminUserUpdateDTO dto) {
        SysUser user = new SysUser();
        user.setNickname(dto.getNickname());
        user.setRealName(dto.getRealName());
        user.setGender(dto.getGender());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setCollege(dto.getCollege());
        user.setGrade(dto.getGrade());
        user.setStudentNo(dto.getStudentNo());
        user.setStatus(dto.getStatus());
        userService.updateUserByAdmin(id, user);
        return Result.success();
    }

    // ---------- 知识分类管理 ----------

    /** 新增知识分类 */
    @PostMapping("/knowledge-category")
    public Result<Void> createCategory(@RequestBody KnowledgeCategory category) {
        knowledgeService.createCategory(category);
        return Result.success();
    }

    /** 修改知识分类 */
    @PutMapping("/knowledge-category")
    public Result<Void> updateCategory(@RequestBody KnowledgeCategory category) {
        knowledgeService.updateCategory(category);
        return Result.success();
    }

    /** 删除知识分类 */
    @DeleteMapping("/knowledge-category/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        knowledgeService.deleteCategory(id);
        return Result.success();
    }

    // ---------- 预约管理 ----------

    /** 预约总览 */
    @GetMapping("/appointments")
    public Result<PageResult<Appointment>> appointments(@RequestParam(required = false) Integer status,
                                                        @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        return Result.success(appointmentService.adminAppointments(status, page, size));
    }

    /** 处理预约 */
    @PutMapping("/appointments/{id}")
    public Result<Void> handleAppointment(@PathVariable Long id, @RequestBody Appointment appointment) {
        appointmentService.adminUpdateAppointment(id, appointment);
        return Result.success();
    }

    /** 删除预约 */
    @DeleteMapping("/appointments/{id}")
    public Result<Void> deleteAppointment(@PathVariable Long id) {
        appointmentService.adminDeleteAppointment(id);
        return Result.success();
    }

    // ---------- 服务配置 ----------

    /** 服务配置与变更日志 */
    @GetMapping("/service-config")
    public Result<Map<String, Object>> serviceConfig() {
        return Result.success(sysConfigService.serviceConfig());
    }

    /** 批量保存服务配置 */
    @PostMapping("/service-config")
    public Result<Void> saveServiceConfig(@RequestBody Map<String, String> configs) {
        sysConfigService.saveServiceConfig(configs);
        return Result.success();
    }

    // ---------- AI 对话配置 ----------

    /** AI 对话配置（apiKey 脱敏返回） */
    @GetMapping("/ai-config")
    public Result<Map<String, Object>> aiConfig() {
        return Result.success(sysConfigService.getAiConfig());
    }

    /** 保存 AI 对话配置（apiKey 为空保留原值） */
    @PostMapping("/ai-config")
    public Result<Void> saveAiConfig(@RequestBody Map<String, String> configs) {
        sysConfigService.saveAiConfig(configs);
        return Result.success();
    }

    /**
     * AI 网关运行时生效状态：直接取自 AiGatewayService 的实时解析结果，
     * 用于确认管理员后台改的配置确实已被对话链路采用（无需重启）。
     */
    @GetMapping("/ai-status")
    public Result<Map<String, Object>> aiStatus() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("callable", aiGatewayService.isModelCallable());
        m.put("model", aiGatewayService.getModel());
        m.put("baseUrl", aiGatewayService.getBaseUrl());
        m.put("maxToken", aiGatewayService.getMaxToken());
        m.put("timeout", aiGatewayService.getTimeout());
        m.put("dailyLimit", aiGatewayService.getDailyLimit());
        return Result.success(m);
    }

    // ---------- 风险与量表统计 ----------

    /** 风险分层分布 */
    @GetMapping("/stats/risk")
    public Result<Map<String, Object>> riskStats() {
        return Result.success(adminService.riskStats());
    }

    /** 量表使用排行 */
    @GetMapping("/stats/scale")
    public Result<List<Map<String, Object>>> scaleStats() {
        return Result.success(adminService.scaleStats());
    }
}
