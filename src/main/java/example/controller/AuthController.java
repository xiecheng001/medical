package example.controller;

import example.dto.*;
import example.response.ApiResponse;
import example.services.UserServices;
import example.user.User;
import example.utils.JwtUtils;
import example.utils.SmsUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserServices userServices;
    private final SmsUtil smsUtil;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    // 1. 账号密码登录 -> 返回 JWT
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@RequestBody LoginRequest request) {
        // 根据 account 自动识别是用户名还是手机号
        User user = findUserByAccount(request.getAccount());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.ok(ApiResponse.error("账号或密码错误"));
        }
        if (!"1".equals(user.getEnabled())) {
            return ResponseEntity.ok(ApiResponse.error("账号未审核或已被禁用"));
        }

        String token = jwtUtils.generateToken(user.getUsername(), user.getLevel(),user.getRole());
        return ResponseEntity.ok(ApiResponse.success(new TokenResponse(token,user.getRole(),user.getLevel())));
    }

    // 辅助方法：根据 account 查找用户
    private User findUserByAccount(String account) {
        // 如果 account 是纯数字且长度为11，按手机号查找；否则按用户名查找
        if (account != null && account.matches("\\d{11}")) {
            return userServices.loadByUserPhone(account);
        } else {
            return userServices.findByUsername(account);
        }
    }

    // 2. 验证码登录
    @PostMapping("/code-login")
    public ResponseEntity<ApiResponse<TokenResponse>> codeLogin(@RequestParam String account,
                                                                @RequestParam String code) {
        // 验证码登录必须使用手机号，强制校验 account 是否为手机号格式
        if (account == null || !account.matches("\\d{11}")) {
            return ResponseEntity.ok(ApiResponse.error("请使用手机号登录"));
        }
        if (!smsUtil.verifyCode(account, code)) {
            return ResponseEntity.ok(ApiResponse.error("验证码错误或已过期"));
        }
        User user = userServices.loadByUserPhone(account);
        if (user == null) {
            return ResponseEntity.ok(ApiResponse.error("用户不存在"));
        }
        if (!"1".equals(user.getEnabled())) {
            return ResponseEntity.ok(ApiResponse.error("账号未审核或已被禁用"));
        }

        String token = jwtUtils.generateToken(user.getUsername(), user.getLevel(), user.getRole());
        smsUtil.clearCode(account);
        return ResponseEntity.ok(ApiResponse.success(new TokenResponse(token, user.getRole(), user.getLevel())));
    }

    // 3. 注册
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody UserRegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return ResponseEntity.ok(ApiResponse.error("两次密码输入不一致"));
        }
        // 校验验证码
        if (!smsUtil.verifyCode(dto.getPhone(), dto.getCode())) {
            return ResponseEntity.ok(ApiResponse.error("验证码错误或已过期"));
        }

        boolean success = userServices.register(dto);
        smsUtil.clearCode(dto.getPhone());
        return success ? ResponseEntity.ok(ApiResponse.success("注册成功，等待管理员审核"))
                : ResponseEntity.ok(ApiResponse.error("用户名或手机号已存在"));
    }

    // 4. 发送验证码（注册/登录/找回密码共用）
    @PostMapping("/send-code")
    public ResponseEntity<ApiResponse<String>> sendCode(@RequestParam String phone,
                                                        @RequestParam(required = false) String type) {
        if (phone == null || phone.length() != 11) {
            return ResponseEntity.ok(ApiResponse.error("手机号格式错误"));
        }

        if ("register".equals(type)) {
            // 注册：手机号必须不存在
            if (userServices.loadByUserPhoneOptional(phone).isPresent()) {
                return ResponseEntity.ok(ApiResponse.error("该手机号已注册"));
            }
        } else if ("login".equals(type) || "forgot".equals(type)) {
            // 登录/找回密码：手机号必须存在
            if (userServices.loadByUserPhoneOptional(phone).isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error("该手机号未注册"));
            }
        }
        // 发送验证码
        smsUtil.sendVerificationCode(phone);
        return ResponseEntity.ok(ApiResponse.success("验证码已发送"));
    }

    // 5. 重置密码
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody PasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.ok(ApiResponse.error("两次密码输入不一致"));
        }
        if (!smsUtil.verifyCode(request.getPhone(), request.getCode())) {
            return ResponseEntity.ok(ApiResponse.error("验证码错误"));
        }
        boolean ok = userServices.resetPassword(request.getName(), request.getNewPassword());
        smsUtil.clearCode(request.getPhone());
        return ok ? ResponseEntity.ok(ApiResponse.success("密码重置成功"))
                : ResponseEntity.ok(ApiResponse.error("密码重置失败"));
    }

    // 6. 获取当前用户信息（根据 Token）
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> currentUser(@RequestHeader("Authorization") String bearer) {
        String token = bearer.replace("Bearer ", "");
        String username = jwtUtils.getUsernameFromToken(token);
        User user = userServices.findByUsername(username);
        return ResponseEntity.ok(ApiResponse.success(user));
    }
}