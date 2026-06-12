package example.services.impl;

import example.dao.BlacklistRepository;
import example.dao.UserRepository;
import example.dto.UserRegisterDTO;
import example.services.UserServices;
import example.user.Blacklist;
import example.user.User;
import example.utils.SmsUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServicesImpl implements UserServices {

    private final UserRepository userRepository;
    private final BlacklistRepository blacklistRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final SmsUtil smsUtil;

    @Override
    public boolean register(UserRegisterDTO registerDTO) {
        // 1. 检查是否在黑名单中
        if (blacklistRepository.existsByPhone(registerDTO.getPhone())) {
            throw new RuntimeException("该手机号已被禁止注册");
        }

        // 2. 检查用户名是否已存在
        if (userRepository.findByName(registerDTO.getName()) != null) {
            throw new RuntimeException("该用户已被注册");
        }

        // 3. 检查手机号是否已存在
        if (userRepository.findByPhone(registerDTO.getPhone()) != null) {
            throw new RuntimeException("该手机号已被注册");
        }

        // 4. 校验两次密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new RuntimeException("两次密码不一致，请重新输入");
        }

        // 5. 验证验证码
        if (!smsUtil.verifyCode(registerDTO.getPhone(), registerDTO.getCode())) {
            throw new RuntimeException("无效验证码");
        }

        // 6. 创建用户对象
        User user = new User();
        user.setName(registerDTO.getName());
        user.setRealName(registerDTO.getRealName());
        user.setIdCard(registerDTO.getIdCard());
        user.setPhone(registerDTO.getPhone());
        // 密码加密
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setLevel(0);

        String role = registerDTO.getRole();
        if (!"ROLE_PATIENT".equals(role) && !"ROLE_DOCTOR".equals(role) && !"ROLE_HEAD_NURSE".equals(role)) {
            throw new RuntimeException("非法角色");
        }
        user.setRole(role);

        // 医生特有字段
        if ("ROLE_DOCTOR".equals(role)) {
            user.setCertificateNo(registerDTO.getCertificateNo());
            user.setCertificateImages(registerDTO.getCertificateImages());
        }
        // 默认禁用状态（待审核）
        user.setEnabled("0");
        // 设置创建时间和更新时间
        user.setCreateTime(LocalDateTime.now());

        // 5. 保存用户到数据库
        userRepository.save(user);

        smsUtil.clearCode(registerDTO.getPhone());

        return true;
    }

    @Override
    public UserDetails loadUserByUsername(String name) throws UsernameNotFoundException{
        User user = userRepository.findByName(name);
        if(user == null){
            throw new UsernameNotFoundException("用户不存在：" + name);
        }
        return  user;
    }

    @Override
    public User loadByUserPhone(String phone) throws UsernameNotFoundException{
        User user = userRepository.findByPhone(phone);
         if(user == null){
            throw new UsernameNotFoundException("手机号不存在：" + phone);
        }
        return user;
    }

    /** 查询所有用户 */
    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    /** 根据名字查询 */
    @Override
    public User findByUsername(String name) {
        return userRepository.findByName(name);
    }

    /** 更新用户状态（是否启用） */
    @Override
    public boolean updateUserStatus(String name, String enabled) {
        User user = userRepository.findByName(name);
        if(user == null){
            return false;
        }
        user.setEnabled(enabled);
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        return true;
    }

    /**
     * 审核通过用户
     */
    @Override
    @Transactional
    public boolean approveUser(Long id,int  level) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null || !"0".equals(user.getEnabled().replaceAll("[\"']","").trim())) {
            return false;
        }

        user.setEnabled("1");
        user.setLevel(level);
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        return true;
    }

    /**
     * 删除用户
     */
    @Override
    @Transactional // 事务注解
    public boolean deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }

        userRepository.deleteById(id);
        return true;
    }

    /** 查询手机号与用户匹配 */
    @Override
    public Optional<User> loadByUserPhoneOptional(String phone) {
        return Optional.ofNullable(userRepository.findByPhone(phone));
    }

    /** 重置密码 */
    @Override
    public boolean resetPassword(String name, String newPassword) {
        User user = userRepository.findByName(name);
        if (user == null) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        return true;
    }

    /**
     * 拒绝用户并可选加入分类黑名单
     */
    @Transactional
    public boolean rejectUser(Long id, String reason, boolean addToBlacklist) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null || !"0".equals(user.getEnabled().replaceAll("[\"']", "").trim())) {
            return false;
        }

        // 更新状态为已拒绝
        user.setEnabled("2");
        user.setLevel(-1);
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);

        // 加入黑名单
        if (addToBlacklist) {
            Blacklist b1 = new Blacklist();
            b1.setPhone(user.getPhone());
            b1.setReason(reason);
            b1.setType(Blacklist.BlacklistType.PATIENT);
            blacklistRepository.save(b1);
        }
        return true;
    }
}
