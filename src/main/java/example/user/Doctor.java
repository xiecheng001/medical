package example.user;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity
@Table(name = "doctorschedule")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Doctor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private User doctor;

    private int dayOfWeek; // 1=周一, 7=周日

    private LocalTime startTime;

    private LocalTime endTime;

    private int maxPatients = 1;

}