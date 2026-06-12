package example.user;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "missedrecords")
public class MissedRecord {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User patient;

    private LocalDateTime missedTime;
}