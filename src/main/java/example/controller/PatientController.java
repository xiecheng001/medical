package example.controller;

import example.dao.AppointmentRepository;
import example.dao.DoctorRepository;  // 排班仓储
import example.dao.UserRepository;
import example.dto.AppointmentRequest;
import example.response.ApiResponse;
import example.services.MinLevel;
import example.user.Appointment;
import example.user.Doctor;         // 排班实体
import example.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
@MinLevel(1)   // 患者及以上级别均可访问
public class PatientController {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DoctorRepository scheduleRepository;

    // ==================== 仪表盘 ====================
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard(Authentication auth) {
        User patient = userRepository.findByName(auth.getName());
        List<Appointment> upcoming = appointmentRepository
                .findTop3ByPatientAndStatusAndAppointmentTimeAfterOrderByAppointmentTimeAsc(
                        patient, Appointment.Status.BOOKED, LocalDateTime.now());

        List<Map<String, Object>> upcomingList = upcoming.stream().map(a -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", a.getId());
            m.put("doctorName", a.getDoctor().getRealName());
            m.put("appointmentTime", a.getAppointmentTime());
            m.put("status", a.getStatus().name());
            Duration diff = Duration.between(LocalDateTime.now(), a.getAppointmentTime());
            m.put("distanceMinutes", diff.toMinutes());
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("upcoming", upcomingList);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== 医生列表（科室筛选 / 搜索） ====================
    @GetMapping("/doctors")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listDoctors(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String subDepartment,
            @RequestParam(required = false) String keyword) {

        List<User> doctors;
        if (StringUtils.hasText(keyword)) {
            doctors = userRepository.findByRoleAndEnabledAndRealNameContaining("ROLE_DOCTOR", "1", keyword);
        } else if (StringUtils.hasText(department) || StringUtils.hasText(subDepartment)) {
            doctors = userRepository.findByRoleAndEnabledAndDepartmentAndSubDepartment(
                    "ROLE_DOCTOR", "1", department, subDepartment);
        } else {
            doctors = userRepository.findByLevelGreaterThanEqualAndEnabled(3, "1");  // 使用级别筛选所有医生
        }

        List<Map<String, Object>> list = doctors.stream().map(d -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", d.getId());
            m.put("realName", d.getRealName());
            m.put("department", d.getDepartment());
            m.put("subDepartment", d.getSubDepartment());
            m.put("certificateNo", d.getCertificateNo());
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // ==================== 医生详情（含未来7天可用时段） ====================
    @GetMapping("/doctors/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> doctorDetail(@PathVariable Long id) {
        User doctor = userRepository.findById(id).orElse(null);
        if (doctor == null || !doctor.isDoctor()) {
            return ResponseEntity.ok(ApiResponse.error("医生不存在"));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", doctor.getId());
        result.put("realName", doctor.getRealName());
        result.put("department", doctor.getDepartment());
        result.put("subDepartment", doctor.getSubDepartment());
        result.put("schedule", getAvailableSlots(doctor));
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ==================== 我的预约列表 ====================
    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> myAppointments(Authentication auth) {
        User patient = userRepository.findByName(auth.getName());
        if (patient == null) {
            return ResponseEntity.ok(ApiResponse.error("患者信息不存在"));
        }
        List<Appointment> apps = appointmentRepository
                .findByPatientIdOrderByAppointmentTimeDesc(patient.getId());

        List<Map<String, Object>> list = apps.stream().map(a -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", a.getId());
            m.put("appointmentTime", a.getAppointmentTime());
            m.put("status", a.getStatus().name());
            User doctor = a.getDoctor();
            m.put("doctorName", doctor != null ? doctor.getRealName() : "未知");
            m.put("doctorPhone", doctor != null ? maskPhone(doctor.getPhone()) : "");
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // ==================== 创建预约 ====================
    @PostMapping("/appointments")
    public ResponseEntity<ApiResponse<String>> createAppointment(
            @RequestBody AppointmentRequest request, Authentication auth) {
        User patient = userRepository.findByName(auth.getName());
        User doctor = userRepository.findById(request.getDoctorId()).orElse(null);
        if (doctor == null || !doctor.isDoctor()) {
            return ResponseEntity.ok(ApiResponse.error("医生不存在"));
        }

        LocalDateTime time = request.getAppointmentTime();
        int dayOfWeek = time.getDayOfWeek().getValue();
        List<Doctor> schedules = scheduleRepository.findByDoctorAndDayOfWeek(doctor, dayOfWeek);
        boolean valid = schedules.stream().anyMatch(s ->
                !time.toLocalTime().isBefore(s.getStartTime()) &&
                        !time.plusHours(1).toLocalTime().isAfter(s.getEndTime()));
        if (!valid) {
            return ResponseEntity.ok(ApiResponse.error("该时间段不可预约"));
        }

        long booked = appointmentRepository.countByDoctorAndAppointmentTimeBetween(
                doctor.getId(), time, time.plusHours(1));
        int maxPatients = schedules.stream().mapToInt(Doctor::getMaxPatients).max().orElse(1);
        if (booked >= maxPatients) {
            return ResponseEntity.ok(ApiResponse.error("该时间段已约满"));
        }

        Appointment app = new Appointment();
        app.setPatient(patient);
        app.setDoctor(doctor);
        app.setAppointmentTime(time);
        app.setStatus(Appointment.Status.BOOKED);
        appointmentRepository.save(app);

        return ResponseEntity.ok(ApiResponse.success("预约成功"));
    }

    // ==================== 取消预约 ====================
    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<ApiResponse<String>> cancel(@PathVariable Long id) {
        Appointment app = appointmentRepository.findById(id).orElse(null);
        if (app == null) return ResponseEntity.ok(ApiResponse.error("预约不存在"));
        if (app.getStatus() != Appointment.Status.BOOKED) {
            return ResponseEntity.ok(ApiResponse.error("当前状态不可取消"));
        }
        app.setStatus(Appointment.Status.CANCELLED);
        appointmentRepository.save(app);
        return ResponseEntity.ok(ApiResponse.success("取消成功"));
    }

    // ==================== 工具方法 ====================
    private String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    // 计算未来7天内的可用时段
    private List<Map<String, Object>> getAvailableSlots(User doctor) {
        List<Doctor> schedules = scheduleRepository.findByDoctor(doctor);
        if (schedules.isEmpty()) return Collections.emptyList();

        List<Map<String, Object>> slots = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < 7; i++) {
            LocalDate date = today.plusDays(i);
            int dayOfWeek = date.getDayOfWeek().getValue();
            List<Doctor> daySchedules = schedules.stream()
                    .filter(s -> s.getDayOfWeek() == dayOfWeek)
                    .toList();

            for (Doctor sch : daySchedules) {
                LocalTime start = sch.getStartTime();
                LocalTime end = sch.getEndTime();
                while (start.isBefore(end)) {
                    LocalDateTime slotStart = LocalDateTime.of(date, start);
                    LocalDateTime slotEnd = slotStart.plusHours(1);
                    long booked = appointmentRepository.countByDoctorAndAppointmentTimeBetween(
                            doctor.getId(), slotStart, slotEnd);
                    if (booked < sch.getMaxPatients()) {
                        Map<String, Object> slot = new HashMap<>();
                        slot.put("startTime", slotStart.toString());
                        slot.put("endTime", slotEnd.toString());
                        slot.put("available", true);
                        slots.add(slot);
                    }
                    start = start.plusHours(1);
                }
            }
        }
        return slots;
    }
}