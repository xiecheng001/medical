package example.user;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "blacklist")
public class Blacklist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false,length = 11)
    private String phone;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BlacklistType type;

    @Column(nullable = false)
    private LocalDateTime createTime;

    private String reason;

    @PrePersist
    protected void onCreate() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
    }

    public enum BlacklistType {
        DOCTOR,     //医生
        PATIENT,    //患者
        DRUG        //药品
    }
}
