package example.dao;

import example.user.Appointment;
import example.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    long countByAppointmentTimeBetween(LocalDateTime localDateTime, LocalDateTime localDateTime1);

    List<Appointment> findByPatientIdOrderByAppointmentTimeDesc(Long patientId);

    List<Appointment> findByDoctorIdAndAppointmentTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);

    long countByDoctorAndAppointmentTimeBetween(Long doctorId, LocalDateTime start, LocalDateTime end);

    List<Appointment> findTop3ByPatientAndStatusAndAppointmentTimeAfterOrderByAppointmentTimeAsc(User patient, Appointment.Status status, LocalDateTime after);
}
