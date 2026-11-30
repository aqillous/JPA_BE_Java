package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.AuditLog;
import ABB.Tech.Class2.test.enums.AuditStatus;
import ABB.Tech.Class2.test.repository.AuditLogRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(
            String action,
            String entityName,
            Long entityId,
            AuditStatus status,
            String message
    ){
        AuditLog auditLog = new AuditLog();

        auditLog.setAction(action);
        auditLog.setEntity_name(entityName);
        auditLog.setEntity_id(entityId);
        auditLog.setStatus(status);
        auditLog.setMessage(message);

        auditLogRepository.save(auditLog);
    }


}
