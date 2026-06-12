package example.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "用户名不能为空")
    private String name;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    // 身份证号
    @Column(unique = true, length = 18)
    private String idCard;

    // 资格证书编号（仅医生角色填写）
    private String certificateNo;
    // 片存储路径
    @Column(length = 500)
    private String certificateImages;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "手机号不能为空")
    @Size(max = 11)
    private String phone;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "密码不能为空,且不少于6位")
    @Size(min = 6)
    private String password;

    private String department;

    private String subDepartment;

    @Column(nullable = false)
    private int level = 0;   // 默认待审核

    // 可选：保留原有 role 字段用于标识具体身份（如护士长），但权限判定以 level 为主
    private String role;      // ROLE_DOCTOR / ROLE_HEAD_NURSE / ROLE_PATIENT 等

    private String enabled;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    // 辅助判断方法
    public boolean isDoctor() {
        return level >= 3;
    }
    public boolean isHeadNurse() {
        return level == 3 && "ROLE_HEAD_NURSE".equals(role);
    }
    /**
     * 将数据库中的角色字符串转为 Spring Security 的权限对象
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        List<GrantedAuthority> auth = new ArrayList<>();
        //基于角色权限
        if (role != null){
            auth.add(new SimpleGrantedAuthority(role));
        }
        //基于级别的权限
        auth.add(new SimpleGrantedAuthority("LEVEL_" + level));
        return auth;
    }

    @Override
    public String getUsername() {
        // 使用用户名作为登录账号
        return name;
    }

    public String getUserPhone(){
        return phone;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 账号未过期
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // 账号未锁定
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 凭证未过期
    }

    @Override
    public boolean isEnabled() {
        // 黑名单用户强制禁用，否则检查 enable 值
        return level != -1 && "1".equals(enabled);
    }
}
