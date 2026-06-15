package com.configui.backend.repository;

import com.configui.backend.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    @Query("SELECT al FROM AuditLog al LEFT JOIN FETCH al.actor ORDER BY al.createdAt DESC")
    List<AuditLog> findAllOrderByCreatedAtDesc();
}
