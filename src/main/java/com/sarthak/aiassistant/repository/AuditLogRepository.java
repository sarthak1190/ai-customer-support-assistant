package com.sarthak.aiassistant.repository;

import com.sarthak.aiassistant.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
