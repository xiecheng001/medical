package example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 20, message = "用户名长度必须在2-20个字符之间")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Size(min = 11, max = 11, message = "手机号必须是11位数字")
    private String phone;

    // 新增：真实姓名
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    // 新增：身份证号
    @Size(min = 18, max = 18, message = "身份证号必须为18位")
    private String idCard;

    // 新增：角色（ROLE_PATIENT 或 ROLE_DOCTOR）
    @NotBlank(message = "角色不能为空")
    private String role;

    // 医生资质字段（选填）
    private String certificateNo;       // 执业证书编号
    private String certificateImages;   // 证书图片路径（多张用逗号分隔）

    @NotBlank(message = "验证码不能为空")
    @Size(min = 6, max = 6, message = "验证码必须是6位数字")
    private String code;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
