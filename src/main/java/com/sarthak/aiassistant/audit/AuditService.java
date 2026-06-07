package com.sarthak.aiassistant.audit;

import com.sarthak.aiassistant.config.CorrelationIdFilter;
import com.sarthak.aiassistant.entity.AuditLog;
import com.sarthak.aiassistant.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String eventType, String userId, String conversationId, String details) {
        String requestId = MDC.get(CorrelationIdFilter.MDC_KEY);
        try {
            auditLogRepository.save(new AuditLog(eventType, userId, conversationId, requestId, details));
        } catch (RuntimeException ex) {
            log.warn("Failed to persist audit log eventType={}", eventType, ex);
        }
    }
}
