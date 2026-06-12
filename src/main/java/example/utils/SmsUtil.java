package example.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
@Slf4j
public class SmsUtil {
    // 存储手机号和验证码的映射（实际项目中使用Redis，设置过期时间）
    private final Map<String, String> verificationCodes = new HashMap<>();

    /**
     * 生成并发送验证码
     * @param phone 手机号
     * @return 生成的验证码
     */
    public String sendVerificationCode(String phone) {
        // 生成6位数字验证码
        String code = String.format("%06d", new Random().nextInt(1000000));

        // 存储验证码（实际项目中设置5分钟过期）
        verificationCodes.put(phone, code);

        // 模拟发送短信
        log.info("【模拟短信】向手机号{}发送验证码：{}", phone, code);

        return code;
    }

    /**
     * 验证验证码是否正确
     * @param phone 手机号
     * @param code 用户输入的验证码
     * @return true-正确，false-错误
     */
    public boolean verifyCode(String phone, String code) {
        String storedCode = verificationCodes.get(phone);
        return storedCode != null && storedCode.equals(code);
    }

    /**
     * 清除验证码
     * @param phone 手机号
     */
    public void clearCode(String phone) {
        verificationCodes.remove(phone);
    }
}

