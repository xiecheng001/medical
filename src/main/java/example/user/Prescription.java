package example.user;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "prescription")
public class Prescription {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User doctor;

    @ManyToOne
    private User patient;

    private String content;        // 处方内容

    private String status;         // PENDING, APPROVED, REJECTED

    private LocalDateTime createTime;
}
