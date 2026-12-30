package com.mentalhealth.controller;

import com.mentalhealth.common.AuthContext;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.common.Result;
import com.mentalhealth.common.RoleRequired;
import com.mentalhealth.dto.AppointmentDTO;
import com.mentalhealth.entity.Appointment;
import com.mentalhealth.entity.SysUser;
import com.mentalhealth.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端 - 咨询预约
 */
@RestController
@RequestMapping("/api/appointment")
@RoleRequired
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /** 可预约心理服务人员列表 */
    @GetMapping("/counselors")
    public Result<List<SysUser>> counselors() {
        return Result.success(appointmentService.counselors());
    }

    /** 发起预约 */
    @PostMapping("/book")
    public Result<Appointment> book(@Valid @RequestBody AppointmentDTO dto) {
        return Result.success(appointmentService.book(AuthContext.getUserId(), dto));
    }

    /** 我的预约 */
    @GetMapping("/my")
    public Result<PageResult<Appointment>> my(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.success(appointmentService.myAppointments(AuthContext.getUserId(), page, size));
    }

    /** 取消预约 */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String cancelReason) {
        appointmentService.cancel(AuthContext.getUserId(), id, cancelReason);
        return Result.success();
    }

    /** 预约详情 */
    @GetMapping("/{id}")
    public Result<Appointment> detail(@PathVariable Long id) {
        return Result.success(appointmentService.detail(id));
    }
}
