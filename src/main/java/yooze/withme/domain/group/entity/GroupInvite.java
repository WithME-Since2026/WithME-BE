package yooze.withme.domain.group.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "group_invites")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GroupInvite {

    @Id
    @Column(name = "group_id")
    private Long groupId;

    @Column(nullable = false, length = 36)
    private String code;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public GroupInvite(Long groupId, String code, Instant expiresAt) {
        this.groupId = groupId;
        renew(code, expiresAt);
    }

    public void renew(String code, Instant expiresAt) {
        this.code = code;
        this.expiresAt = expiresAt;
    }
}
