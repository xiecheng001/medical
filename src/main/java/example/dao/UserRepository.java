package example.dao;

import example.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User,Long> {

    User findByName(String userName);

    User findByPhone(String phone);

    long countByRoleAndEnabled(String roleDoctor, String number);

    List<User> findByRoleAndEnabledAndRealNameContaining(String role, String enabled, String keyword);

    List<User> findByRoleAndEnabledAndDepartmentAndSubDepartment(String role, String enabled, String department, String subDepartment);

    List<User> findByRoleAndEnabled(String role, String enabled);

    List<User> findByLevelGreaterThanEqualAndEnabled(int i, String number);
}
