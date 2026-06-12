package example.config;

import example.dao.UserRepository;
import example.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class AdminInit implements CommandLineRunner {

    private final UserRepository userRepository;
    private  final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        //检查是否存在管理员
        if (userRepository.findByName("admin")==null){
            User user = new User();
            user.setName("admin");
            user.setRealName("admin");
            user.setPhone("00000000000");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setRole("ROLE_ADMIN");
            user.setEnabled("1");
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userRepository.save(user);
            System.out.println("管理员用户已创建：admin,admin123");
        }
    }
}
