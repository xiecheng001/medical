package example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class PasswordConfig {
    /** 密码编码器 */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        // 成本因子：10-12之间，每增加1，计算时间翻倍
        // 10：约10ms/次加密
        // 12：约40ms/次加密
        return new BCryptPasswordEncoder(12);
    }
}
