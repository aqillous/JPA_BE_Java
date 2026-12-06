package ABB.Tech.Class2.test.entity;

import ABB.Tech.Class2.test.enums.AuditStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name="audit_logs")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "action" , nullable = false ,length = 50)
    private String action;

    @Column(name = "entity_name", nullable = false, length = 50)
    private String entity_name;

    @Column(name = "entity_id")
    private Long entity_id;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AuditStatus status;

    @Column(name = "message" , length = 500)
    private String message;

    @Column(name = "created_at" , nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
