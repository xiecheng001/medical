package example.user;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "appointment")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User patient;       // 患者

    @ManyToOne
    private User doctor;        // 医生

    private LocalDateTime appointmentTime; // 预约时段

    @Enumerated(EnumType.STRING)
    private Status status;      // BOOKED, COMPLETED, CANCELLED, MISSED

    private LocalDateTime createTime;

    public enum Status {
        BOOKED,
        COMPLETED,
        CANCELLED,
        MISSED
    }
}
