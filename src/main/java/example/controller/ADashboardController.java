package example.controller;

import example.dao.BlacklistRepository;
import example.dao.UserRepository;
import example.response.ApiResponse;
import example.services.MinLevel;
import example.user.Blacklist;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@MinLevel(7)                     // 副院长及以上可查看仪表盘统计
public class ADashboardController {

    private final UserRepository userRepository;
    private final BlacklistRepository blacklistRepository;
    // 预约相关统计暂未实现，先注释掉，避免依赖注入失败
    // private final AppointmentRepository appointmentRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard() {
        Map<String, Object> data = new HashMap<>();

        // 用户统计
        long totalUsers = userRepository.count();
        long pendingDoctors = userRepository.countByRoleAndEnabled("ROLE_DOCTOR", "0");
        long pendingPatients = userRepository.countByRoleAndEnabled("ROLE_PATIENT", "0");
        long approvedDoctors = userRepository.countByRoleAndEnabled("ROLE_DOCTOR", "1");

        // 黑名单统计
        long totalBlacklist = blacklistRepository.count();
        long doctorBlacklist = blacklistRepository.countByType(Blacklist.BlacklistType.DOCTOR);
        long patientBlacklist = blacklistRepository.countByType(Blacklist.BlacklistType.PATIENT);

        // 今日预约统计（预留字段，待预约模块完成后恢复真实查询）
        long todayAppointments = 0;

        data.put("totalUsers", totalUsers);
        data.put("pendingDoctors", pendingDoctors);
        data.put("pendingPatients", pendingPatients);
        data.put("approvedDoctors", approvedDoctors);
        data.put("totalBlacklist", totalBlacklist);
        data.put("doctorBlacklist", doctorBlacklist);
        data.put("patientBlacklist", patientBlacklist);
        data.put("todayAppointments", todayAppointments);

        return ResponseEntity.ok(ApiResponse.success(data));
    }
}