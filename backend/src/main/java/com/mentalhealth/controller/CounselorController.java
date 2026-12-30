package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.ConsultationSaveDTO;
import com.mentalhealth.dto.FollowUpDTO;
import com.mentalhealth.dto.ScheduleDTO;
import com.mentalhealth.entity.Appointment;
import com.mentalhealth.entity.ConsultationRecord;
import com.mentalhealth.entity.FollowUp;
import com.mentalhealth.entity.HelpRequest;
import com.mentalhealth.entity.SelfHelpTool;
import com.mentalhealth.service.AppointmentService;
import com.mentalhealth.service.AuthorizationService;
import com.mentalhealth.service.ConsultationService;
import com.mentalhealth.service.CounselorService;
import com.mentalhealth.service.FollowUpService;
import com.mentalhealth.service.HelpService;
import com.mentalhealth.service.ToolService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 心理服务人员端
 */
@RestController
@RequestMapping("/api/counselor")
@RoleRequired("COUNSELOR")
public class CounselorController {

    private final AppointmentService appointmentService;
    private final ConsultationService consultationService;
    private final AuthorizationService authorizationService;
    private final HelpService helpService;
    private final FollowUpService followUpService;
    private final CounselorService counselorService;
    private final ToolService toolService;

    public CounselorController(AppointmentService appointmentService, ConsultationService consultationService,
                               AuthorizationService authorizationService, HelpService helpService,
                               FollowUpService followUpService, CounselorService counselorService,
                               ToolService toolService) {
        this.appointmentService = appointmentService;
        this.consultationService = consultationService;
        this.authorizationService = authorizationService;
        this.helpService = helpService;
        this.followUpService = followUpService;
        this.counselorService = counselorService;
        this.toolService = toolService;
    }

    // ---------- 预约管理 ----------

    /** 我的预约列表 */
    @GetMapping("/appointments")
    public Result<PageResult<Appointment>> appointments(@RequestParam(required = false) Integer status,
                                                        @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        return Result.success(appointmentService.counselorAppointments(AuthContext.getUserId(), status, page, size));
    }

    /** 今日排班 */
    @GetMapping("/appointments/today")
    public Result<List<Appointment>> today() {
        return Result.success(appointmentService.todaySchedule(AuthContext.getUserId()));
    }

    /** 确认预约 0->1 */
    @PostMapping("/appointments/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        appointmentService.confirm(id);
        return Result.success();
    }

    /** 完成预约 1->2 */
    @PostMapping("/appointments/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        appointmentService.complete(id);
        return Result.success();
    }

    // ---------- 咨询记录 ----------

    /** 填写咨询记录 */
    @PostMapping("/consultations")
    public Result<ConsultationRecord> saveConsultation(@Valid @RequestBody ConsultationSaveDTO dto) {
        return Result.success(consultationService.saveRecord(AuthContext.getUserId(), dto));
    }

    /** 我的咨询记录列表 */
    @GetMapping("/consultations")
    public Result<PageResult<ConsultationRecord>> consultations(@RequestParam(defaultValue = "1") int page,
                                                                @RequestParam(defaultValue = "10") int size) {
        return Result.success(consultationService.counselorRecords(AuthContext.getUserId(), page, size));
    }

    /** 咨询记录详情 */
    @GetMapping("/consultations/{id}")
    public Result<Map<String, Object>> consultationDetail(@PathVariable Long id) {
        return Result.success(consultationService.recordDetail(id));
    }

    // ---------- 授权学生数据 ----------

    /** 已授权学生列表 */
    @GetMapping("/students")
    public Result<List<Long>> students() {
        return Result.success(authorizationService.authorizedUserIds(AuthContext.getUserId()));
    }

    /** 查看已授权学生的心理数据（仅 authorized=1） */
    @GetMapping("/students/{studentId}/data")
    public Result<Map<String, Object>> studentData(@PathVariable Long studentId) {
        return Result.success(authorizationService.studentData(AuthContext.getUserId(), studentId));
    }

    // ---------- 紧急求助 ----------

    /** 求助列表 */
    @GetMapping("/help")
    public Result<PageResult<HelpRequest>> help(@RequestParam(required = false) Integer status,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return Result.success(helpService.listAll(status, page, size));
    }

    /** 处理求助 0->1->2 */
    @PostMapping("/help/{id}/process")
    public Result<Void> processHelp(@PathVariable Long id, @RequestParam Integer status) {
        helpService.process(AuthContext.getUserId(), id, status);
        return Result.success();
    }

    // ---------- 回访 ----------

    /** 我的回访列表 */
    @GetMapping("/followups")
    public Result<PageResult<FollowUp>> followups(@RequestParam(required = false) Integer status,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return Result.success(followUpService.list(AuthContext.getUserId(), status, page, size));
    }

    /** 创建回访计划 */
    @PostMapping("/followups")
    public Result<FollowUp> createFollowUp(@Valid @RequestBody FollowUpDTO dto) {
        return Result.success(followUpService.create(AuthContext.getUserId(), dto));
    }

    /** 更新回访状态 */
    @PutMapping("/followups/{id}")
    public Result<Void> updateFollowUp(@PathVariable Long id, @RequestParam Integer status) {
        followUpService.updateStatus(id, status);
        return Result.success();
    }

    /** 回访提醒 */
    @GetMapping("/followups/reminders")
    public Result<List<FollowUp>> reminders() {
        return Result.success(followUpService.reminders(AuthContext.getUserId()));
    }

    // ---------- 工作台 ----------

    /** 工作台概览 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(counselorService.dashboard(AuthContext.getUserId()));
    }

    // ---------- 预约取消 ----------

    /** 服务人员取消预约 */
    @PostMapping("/appointments/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String cancelReason) {
        appointmentService.cancelByCounselor(AuthContext.getUserId(), id, cancelReason);
        return Result.success();
    }

    // ---------- 咨询安排 ----------

    /** 咨询安排列表 */
    @GetMapping("/schedule")
    public Result<List<Appointment>> schedule() {
        return Result.success(appointmentService.schedule(AuthContext.getUserId()));
    }

    /** 新增/调整咨询安排 */
    @PostMapping("/schedule")
    public Result<Appointment> saveSchedule(@Valid @RequestBody ScheduleDTO dto) {
        return Result.success(appointmentService.saveSchedule(AuthContext.getUserId(), dto));
    }

    // ---------- 重点关注 ----------

    /** 重点关注学生（风险分级自动 + 咨询师手动标记） */
    @GetMapping("/focus-students")
    public Result<List<Map<String, Object>>> focusStudents() {
        return Result.success(counselorService.focusStudents(AuthContext.getUserId()));
    }

    /** 可手动标记的学生候选（与本人有过预约的学生） */
    @GetMapping("/focus-students/candidates")
    public Result<List<Map<String, Object>>> focusCandidates() {
        return Result.success(counselorService.focusCandidates(AuthContext.getUserId()));
    }

    /** 手动标记重点关注 */
    @PostMapping("/focus-students/{studentId}")
    public Result<Void> markFocus(@PathVariable Long studentId,
                                  @RequestParam(required = false) String reason) {
        counselorService.markFocus(AuthContext.getUserId(), studentId, reason);
        return Result.success();
    }

    /** 移出重点关注（仅人工标记可移出） */
    @DeleteMapping("/focus-students/{studentId}")
    public Result<Void> unmarkFocus(@PathVariable Long studentId) {
        counselorService.unmarkFocus(AuthContext.getUserId(), studentId);
        return Result.success();
    }

    // ---------- 心理服务资源 ----------

    /** 资源列表 */
    @GetMapping("/resources")
    public Result<List<SelfHelpTool>> resources(@RequestParam(required = false) Integer type) {
        return Result.success(toolService.list(type));
    }

    /** 资源详情 */
    @GetMapping("/resources/{id}")
    public Result<SelfHelpTool> resourceDetail(@PathVariable Long id) {
        return Result.success(toolService.detail(id));
    }

    /** 新增资源 */
    @PostMapping("/resources")
    public Result<Void> createResource(@RequestBody SelfHelpTool tool) {
        toolService.create(tool);
        return Result.success();
    }

    /** 更新资源 */
    @PutMapping("/resources/{id}")
    public Result<Void> updateResource(@PathVariable Long id, @RequestBody SelfHelpTool tool) {
        tool.setId(id);
        toolService.update(tool);
        return Result.success();
    }

    /** 删除资源 */
    @DeleteMapping("/resources/{id}")
    public Result<Void> deleteResource(@PathVariable Long id) {
        toolService.delete(id);
        return Result.success();
    }

    // ---------- 回访提醒 ----------

    /** 手动触发回访提醒 */
    @PostMapping("/followups/{id}/remind")
    public Result<FollowUp> remind(@PathVariable Long id) {
        return Result.success(followUpService.remind(AuthContext.getUserId(), id));
    }

    // ---------- 服务统计 ----------

    /** 我的服务统计 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(counselorService.stats(AuthContext.getUserId()));
    }
}
