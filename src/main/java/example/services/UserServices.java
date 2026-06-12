package example.services;

import example.dto.UserRegisterDTO;
import example.user.Blacklist;
import example.user.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

public interface UserServices extends UserDetailsService {

    //注册
    boolean register(UserRegisterDTO registerDTO);

    //登陆
    User loadByUserPhone(String phone) throws UsernameNotFoundException;

    // 查询所有用户
    List<User> findAllUsers();

    // 根据名字查询用户
    User findByUsername(String name);

    // 更新用户状态
    boolean updateUserStatus(String name, String enabled);

    boolean approveUser(Long id, int  level);

    boolean rejectUser(Long id, String reason, boolean addBlacklist);

    // 删除用户
    boolean deleteUser(Long id);

    // 安全查询
    Optional<User> loadByUserPhoneOptional(String phone);

    // 重置密码
    boolean resetPassword(String name, String newPassword);
}
