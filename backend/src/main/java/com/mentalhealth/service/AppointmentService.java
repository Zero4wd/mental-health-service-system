package com.mentalhealth.service;

import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.*;
import com.mentalhealth.entity.*;
import java.util.List;
import java.util.Map;

/**
 * 咨询预约服务
 */
public interface AppointmentService {

    /** 学生发起预约 */
    Appointment book(Long userId, AppointmentDTO dto);

    PageResult<Appointment> myAppointments(Long userId, int page, int size);

    /** 学生取消预约（0/1 可取消） */
    void cancel(Long userId, Long appointmentId, String cancelReason);

    PageResult<Appointment> counselorAppointments(Long counselorId, Integer status, int page, int size);

    /** 心理服务人员确认预约 0->1 */
    void confirm(Long appointmentId);

    /** 完成预约 1->2 */
    void complete(Long appointmentId);

    Appointment detail(Long id);

    List<Appointment> todaySchedule(Long counselorId);

    /** 可预约心理服务人员列表 */
    List<SysUser> counselors();

    /** 心理服务人员取消预约 */
    void cancelByCounselor(Long counselorId, Long appointmentId, String cancelReason);

    /** 咨询安排列表 */
    List<Appointment> schedule(Long counselorId);

    /** 新增/调整咨询安排 */
    Appointment saveSchedule(Long counselorId, ScheduleDTO dto);

    /** 管理员 - 预约总览 */
    PageResult<Appointment> adminAppointments(Integer status, int page, int size);

    /** 管理员 - 处理预约 */
    void adminUpdateAppointment(Long id, Appointment appointment);

    /** 管理员 - 删除预约 */
    void adminDeleteAppointment(Long id);
}
