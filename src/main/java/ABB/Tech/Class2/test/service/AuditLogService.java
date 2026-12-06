package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.enums.AuditStatus;

public interface AuditLogService {
    void log(
            String action,
            String entityName,
            Long entityId,
            AuditStatus status,
            String message
    );
}
