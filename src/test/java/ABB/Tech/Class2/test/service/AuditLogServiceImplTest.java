package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.AuditLog;
import ABB.Tech.Class2.test.enums.AuditStatus;
import ABB.Tech.Class2.test.repository.AuditLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock AuditLogRepository auditLogRepository;
    @InjectMocks AuditLogServiceImpl service;

    @Test
    void log_savesEntryWithAllFields() {
        service.log("EMPLOYEE_TRANSFER", "Employee", 5L, AuditStatus.SUCCESS, "done");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());
        AuditLog saved = captor.getValue();
        assertThat(saved.getAction()).isEqualTo("EMPLOYEE_TRANSFER");
        assertThat(saved.getEntity_name()).isEqualTo("Employee");
        assertThat(saved.getEntity_id()).isEqualTo(5L);
        assertThat(saved.getStatus()).isEqualTo(AuditStatus.SUCCESS);
        assertThat(saved.getMessage()).isEqualTo("done");
    }
}