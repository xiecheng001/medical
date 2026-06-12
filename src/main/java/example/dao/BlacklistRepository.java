package example.dao;

import example.user.Blacklist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BlacklistRepository extends JpaRepository<Blacklist,Long> {

    boolean existsByPhone(String phone);
    
    List<Blacklist> findByType(Blacklist.BlacklistType blacklistType);

    long countByType(Blacklist.BlacklistType blacklistType);
}
