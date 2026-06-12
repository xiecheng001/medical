package example.controller;

import example.dao.AppointmentRepository;
import example.dao.UserRepository;
import example.response.ApiResponse;
import example.services.MinLevel;
import example.user.Appointment;
import example.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
@MinLevel(3)                     // 3级及以上（医生/护士长/主任等）均可访问
public class DAController {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    /**
     * 获取今日预约列表 + 统计
     */
    @GetMapping("/appointments/today")
    public ResponseEntity<ApiResponse<Map<String, Object>>> todayAppointments(Authentication auth) {
        // 获取当前登录用户（一定是 doctor，因为 MinLevel(3) 已保证）
        String username = auth.getName();
        User doctor = userRepository.findByName(username);
        if (doctor == null) {
            return ResponseEntity.ok(ApiResponse.error("医生信息不存在"));
        }

        LocalDate today = LocalDate.now();
        List<Appointment> todayApps = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(
                doctor.getId(), today.atStartOfDay(), today.plusDays(1).atStartOfDay());

        // 统计
        long pending = todayApps.stream().filter(a -> a.getStatus() == Appointment.Status.BOOKED).count();
        long completed = todayApps.stream().filter(a -> a.getStatus() == Appointment.Status.COMPLETED).count();
        long missed = todayApps.stream().filter(a -> a.getStatus() == Appointment.Status.MISSED).count();

        // 构造返回数据，对患者信息脱敏
        List<Map<String, Object>> list = todayApps.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("appointmentTime", a.getAppointmentTime());
            map.put("status", a.getStatus().name());
            User patient = a.getPatient();
            if (patient != null) {
                map.put("patientName", maskName(patient.getRealName()));
                map.put("patientPhone", maskPhone(patient.getPhone()));
            }
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("appointments", list);
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("today", (long) todayApps.size());
        stats.put("pending", pending);
        stats.put("completed", completed);
        stats.put("missed", missed);
        result.put("stats", stats);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 标记完成
     */
    @PutMapping("/appointments/{id}/complete")
    public ResponseEntity<ApiResponse<String>> complete(@PathVariable Long id, Authentication auth) {
        Appointment app = appointmentRepository.findById(id).orElse(null);
        if (app == null) return ResponseEntity.ok(ApiResponse.error("预约不存在"));
        if (app.getStatus() != Appointment.Status.BOOKED) {
            return ResponseEntity.ok(ApiResponse.error("当前状态不可标记完成"));
        }
        app.setStatus(Appointment.Status.COMPLETED);
        appointmentRepository.save(app);
        return ResponseEntity.ok(ApiResponse.success("操作成功"));
    }

    /**
     * 标记爽约
     */
    @PutMapping("/appointments/{id}/miss")
    public ResponseEntity<ApiResponse<String>> miss(@PathVariable Long id, Authentication auth) {
        Appointment app = appointmentRepository.findById(id).orElse(null);
        if (app == null) return ResponseEntity.ok(ApiResponse.error("预约不存在"));
        if (app.getStatus() != Appointment.Status.BOOKED) {
            return ResponseEntity.ok(ApiResponse.error("当前状态不可标记爽约"));
        }
        app.setStatus(Appointment.Status.MISSED);
        appointmentRepository.save(app);
        // 此处可集成爽约累计与黑名单逻辑（后续扩展）
        return ResponseEntity.ok(ApiResponse.success("操作成功"));
    }

    // --------------- 脱敏工具方法 ---------------
    private String maskName(String name) {
        if (name == null || name.length() <= 1) return name;
        return name.charAt(0) + "**";
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}