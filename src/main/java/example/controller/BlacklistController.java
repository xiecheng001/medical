package example.controller;

import example.dao.BlacklistRepository;
import example.response.ApiResponse;
import example.services.MinLevel;
import example.user.Blacklist;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/blacklist")
@RequiredArgsConstructor
@MinLevel(7)   // 副院长及以上可管理黑名单
public class BlacklistController {

    private final BlacklistRepository blacklistRepository;

    // 获取黑名单列表（支持按类型筛选）
    @GetMapping
    public ResponseEntity<ApiResponse<List<Blacklist>>> list(@RequestParam(required = false) String type) {
        List<Blacklist> list;
        if (type != null) {
            list = blacklistRepository.findByType(Blacklist.BlacklistType.valueOf(type.toUpperCase()));
        } else {
            list = blacklistRepository.findAll();
        }
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    // 添加黑名单（根据类型动态校验输入值）
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<String>> add(@RequestParam String phone,   // 手机号或药品码
                                                   @RequestParam(required = false) String reason,
                                                   @RequestParam(required = false, defaultValue = "PATIENT") String type) {
        Blacklist.BlacklistType bType = Blacklist.BlacklistType.valueOf(type.toUpperCase());
        // 校验规则：药品黑名单校验药品码长度，其他类型校验手机号格式
        if (bType == Blacklist.BlacklistType.DRUG) {
            if (phone == null || phone.trim().length() < 4) {
                return ResponseEntity.ok(ApiResponse.error("药品码至少4位"));
            }
        } else {
            if (phone == null || !phone.matches("\\d{11}")) {
                return ResponseEntity.ok(ApiResponse.error("手机号格式错误"));
            }
        }
        if (blacklistRepository.existsByPhone(phone.trim())) {
            return ResponseEntity.ok(ApiResponse.error("该标识码已存在"));
        }
        Blacklist bl = new Blacklist();
        bl.setPhone(phone.trim());
        bl.setReason(reason == null ? "手动添加" : reason);
        bl.setType(bType);
        blacklistRepository.save(bl);
        return ResponseEntity.ok(ApiResponse.success("添加成功"));
    }

    // 移除黑名单
    @DeleteMapping("/remove/{id}")
    public ResponseEntity<ApiResponse<String>> remove(@PathVariable Long id) {
        if (!blacklistRepository.existsById(id)) {
            return ResponseEntity.ok(ApiResponse.error("记录不存在"));
        }
        blacklistRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("已移除"));
    }
}