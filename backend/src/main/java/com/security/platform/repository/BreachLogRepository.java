package com.security.platform.repository;

import com.security.platform.entity.BreachLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BreachLogRepository extends JpaRepository<BreachLog, Long> {
    Optional<BreachLog> findByPasswordHash(String passwordHash);
}
