package example.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @Column(name = "输入不能为空")
    private String account;

    @NotBlank(message = "密码不能为空")
    private String password;
}
