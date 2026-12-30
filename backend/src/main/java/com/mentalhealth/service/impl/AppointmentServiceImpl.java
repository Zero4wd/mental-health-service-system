package com.mentalhealth.service.impl;

import com.mentalhealth.common.BusinessException;
import com.mentalhealth.common.PageResult;
import com.mentalhealth.dto.AppointmentDTO;
import com.mentalhealth.dto.ScheduleDTO;
import com.mentalhealth.entity.Appointment;
import com.mentalhealth.entity.SysUser;
import com.mentalhealth.mapper.AppointmentMapper;
import com.mentalhealth.mapper.SysUserMapper;
import com.mentalhealth.service.AppointmentService;
import com.mentalhealth.service.LogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 咨询预约服务实现：状态流转 0待确认 -> 1已确认 -> 2已完成 / 3已取消
 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final SysUserMapper sysUserMapper;
    private final LogService logService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FMT_NO_SEC = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** 兼容 yyyy-MM-dd HH:mm 与 yyyy-MM-dd HH:mm:ss 两种时间格式 */
    private LocalDateTime parseAppointmentTime(String time) {
        String t = time == null ? "" : time.trim();
        if (t.length() == 16) {
            return LocalDateTime.parse(t, FMT_NO_SEC);
        }
        return LocalDateTime.parse(t, FMT);
    }

    public AppointmentServiceImpl(AppointmentMapper appointmentMapper, SysUserMapper sysUserMapper, LogService logService) {
        this.appointmentMapper = appointmentMapper;
        this.sysUserMapper = sysUserMapper;
        this.logService = logService;
    }

    @Override
    public Appointment book(Long userId, AppointmentDTO dto) {
        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setCounselorId(dto.getCounselorId());
        appointment.setAppointmentTime(parseAppointmentTime(dto.getAppointmentTime()));
        appointment.setReason(dto.getReason());
        appointment.setStatus(0);
        appointmentMapper.insert(appointment);
        logService.add(userId, "发起预约", "预约咨询时间=" + dto.getAppointmentTime(), null);
        return appointment;
    }

    @Override
    public PageResult<Appointment> myAppointments(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        List<Appointment> list = appointmentMapper.selectByUser(userId, offset, size);
        long total = appointmentMapper.countByUser(userId);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void cancel(Long userId, Long appointmentId, String cancelReason) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null || !appointment.getUserId().equals(userId)) {
            throw new BusinessException("预约不存在");
        }
        if (appointment.getStatus() != 0 && appointment.getStatus() != 1) {
            throw new BusinessException("当前状态不可取消");
        }
        appointmentMapper.updateStatus(appointmentId, 3, cancelReason);
        logService.add(userId, "取消预约", "取消预约ID=" + appointmentId, null);
    }

    @Override
    public PageResult<Appointment> counselorAppointments(Long counselorId, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Appointment> list = appointmentMapper.selectByCounselor(counselorId, status, offset, size);
        long total = appointmentMapper.countByCounselor(counselorId, status);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void confirm(Long appointmentId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (appointment.getStatus() != 0) {
            throw new BusinessException("仅待确认的预约可确认");
        }
        appointmentMapper.updateStatus(appointmentId, 1, null);
        logService.add(appointment.getCounselorId(), "确认预约", "确认预约ID=" + appointmentId, null);
    }

    @Override
    public void complete(Long appointmentId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (appointment.getStatus() != 1) {
            throw new BusinessException("仅已确认的预约可完成");
        }
        appointmentMapper.updateStatus(appointmentId, 2, null);
        logService.add(appointment.getCounselorId(), "完成预约", "完成预约ID=" + appointmentId, null);
    }

    @Override
    public Appointment detail(Long id) {
        return appointmentMapper.selectById(id);
    }

    @Override
    public List<Appointment> todaySchedule(Long counselorId) {
        LocalDateTime now = LocalDateTime.now();
        String start = now.toLocalDate().atStartOfDay().format(FMT);
        String end = now.toLocalDate().plusDays(1).atStartOfDay().format(FMT);
        return appointmentMapper.selectTodayByCounselor(counselorId, start, end);
    }

    @Override
    public List<SysUser> counselors() {
        return sysUserMapper.selectAll("COUNSELOR", null);
    }

    @Override
    public void cancelByCounselor(Long counselorId, Long appointmentId, String cancelReason) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null || !appointment.getCounselorId().equals(counselorId)) {
            throw new BusinessException("预约不存在");
        }
        if (appointment.getStatus() == 2 || appointment.getStatus() == 3) {
            throw new BusinessException("当前状态不可取消");
        }
        appointmentMapper.updateStatus(appointmentId, 3, cancelReason);
        logService.add(counselorId, "取消预约", "服务人员取消预约ID=" + appointmentId, null);
    }

    @Override
    public List<Appointment> schedule(Long counselorId) {
        return appointmentMapper.selectAllByCounselor(counselorId);
    }

    @Override
    public Appointment saveSchedule(Long counselorId, ScheduleDTO dto) {
        if (dto.getAppointmentId() != null) {
            Appointment exist = appointmentMapper.selectById(dto.getAppointmentId());
            if (exist == null || !exist.getCounselorId().equals(counselorId)) {
                throw new BusinessException("咨询安排不存在");
            }
            Appointment upd = new Appointment();
            upd.setId(dto.getAppointmentId());
            if (dto.getAppointmentTime() != null) {
                upd.setAppointmentTime(LocalDateTime.parse(dto.getAppointmentTime(), FMT));
            }
            upd.setReason(dto.getReason());
            appointmentMapper.update(upd);
            return appointmentMapper.selectById(dto.getAppointmentId());
        }
        Appointment appointment = new Appointment();
        appointment.setCounselorId(counselorId);
        appointment.setUserId(dto.getUserId());
        appointment.setAppointmentTime(LocalDateTime.parse(dto.getAppointmentTime(), FMT));
        appointment.setReason(dto.getReason());
        appointment.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        appointmentMapper.insert(appointment);
        logService.add(counselorId, "新增咨询安排", "时间=" + dto.getAppointmentTime(), null);
        return appointment;
    }

    @Override
    public PageResult<Appointment> adminAppointments(Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Appointment> list = appointmentMapper.selectAll(status, offset, size);
        long total = appointmentMapper.countAll(status);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void adminUpdateAppointment(Long id, Appointment appointment) {
        Appointment exist = appointmentMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("预约不存在");
        }
        appointment.setId(id);
        appointmentMapper.update(appointment);
        logService.add(null, "处理预约", "管理员处理预约ID=" + id, null);
    }

    @Override
    public void adminDeleteAppointment(Long id) {
        appointmentMapper.deleteById(id);
        logService.add(null, "删除预约", "管理员删除预约ID=" + id, null);
    }
}
