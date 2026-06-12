package example.controller;

import example.dao.BlacklistRepository;
import example.dao.UserRepository;
import example.response.ApiResponse;
import example.services.MinLevel;              // 自定义级别注解
import example.services.UserServices;
import example.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {   // 移除类上的 @PreAuthorize，由方法注解控制

    private final UserServices userServices;
    private final UserRepository userRepository;
    private final BlacklistRepository blacklistRepository;

    // 获取所有用户（可按状态筛选） —— 科长及以上
    @GetMapping("/users")
    @MinLevel(6)
    public ResponseEntity<ApiResponse<List<User>>> users(@RequestParam(required = false) String enabled) {
        List<User> all = userServices.findAllUsers();
        if (enabled != null) {
            all = all.stream().filter(u -> enabled.equals(u.getEnabled())).collect(Collectors.toList());
        }
        return ResponseEntity.ok(ApiResponse.success(all));
    }

    // 查看用户详情（脱敏） —— 科长及以上
    @GetMapping("/users/{id}")
    @MinLevel(6)
    public ResponseEntity<ApiResponse<User>> getUserDetail(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.ok(ApiResponse.error("用户不存在"));
        }
        user.setRealName(maskRealName(user.getRealName()));
        user.setIdCard(maskIdCard(user.getIdCard()));
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    // 审核通过并分配级别 —— 科长及以上，且只能分配比自己低的级别
    @PutMapping("/users/{id}/approve")
    @MinLevel(6)
    public ResponseEntity<ApiResponse<String>> approve(@PathVariable Long id,
                                                       @RequestParam int level,
                                                       Authentication auth) {
        User operator = userRepository.findByName(auth.getName());
        if (operator.getLevel() <= level) {
            return ResponseEntity.ok(ApiResponse.error("不能分配同级或更高级别"));
        }
        boolean ok = userServices.approveUser(id, level);
        return ok ? ResponseEntity.ok(ApiResponse.success("审核通过并分配级别成功"))
                : ResponseEntity.ok(ApiResponse.error("操作失败"));
    }

    // 拒绝用户（可选加入黑名单） —— 科长及以上
    @PutMapping("/users/{id}/reject")
    @MinLevel(6)
    public ResponseEntity<ApiResponse<String>> reject(@PathVariable Long id,
                                                      @RequestParam String reason,
                                                      @RequestParam(defaultValue = "false") boolean addToBlacklist) {
        boolean ok = userServices.rejectUser(id, reason, addToBlacklist);
        return ok ? ResponseEntity.ok(ApiResponse.success("操作成功"))
                : ResponseEntity.ok(ApiResponse.error("操作失败"));
    }

    // 删除用户 —— 仅超级管理员
    @DeleteMapping("/users/{id}")
    @MinLevel(9)
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userServices.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功"));
    }

    // --- 脱敏工具方法 ---
    private String maskRealName(String name) {
        if (name == null || name.length() <= 1) return name;
        return name.charAt(0) + "**";
    }

    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) return idCard;
        return idCard.substring(0, 3) + "***********" + idCard.substring(14);
    }
}