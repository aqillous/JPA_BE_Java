package ABB.Tech.Class2.test.entity;

import ABB.Tech.Class2.test.converter.RoleConverter;
import ABB.Tech.Class2.test.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username" , nullable = false, unique = true , length = 50)
    private String username;

    @Column(name = "email" , nullable = false, unique = true , length = 100)
    private String email;

    @Column(name = "password" , nullable = false, length = 100)
    private String password;

    @Column(name = "role_id", nullable = false)
    @Convert(converter = RoleConverter.class)
    private Role role;

    @Column(name = "enabled" , nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(name = "password_changed_at")
    private Instant passwordChangedAt;

    @CreationTimestamp
    @Column(name = "created_at" , nullable = false, updatable = false)
    private Instant createdAt;
}
