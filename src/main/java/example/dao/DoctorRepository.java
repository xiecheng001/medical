package example.dao;

import example.user.Doctor;
import example.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findByDoctor(User doctor);

    List<Doctor> findByDoctorAndDayOfWeek(User doctor,int day);

}
