package example.user;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "operationlog")
public class OperationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String operator;      // 操作人用户名
    private String action;        // 操作描述
    private String ip;
    private LocalDateTime createTime = LocalDateTime.now();
}
