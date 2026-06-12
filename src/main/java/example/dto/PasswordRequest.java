package example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordRequest {
    @NotBlank(message = "用户名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Size(min = 11, max = 11)
    private String phone;

    @NotBlank(message = "验证码不能为空")
    @Size(min = 6, max = 6)
    private String code;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20)
    private String newPassword;

    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
