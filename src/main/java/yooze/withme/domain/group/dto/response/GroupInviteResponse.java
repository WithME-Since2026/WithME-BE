package yooze.withme.domain.group.dto.response;

import java.time.Instant;

public record GroupInviteResponse(Long groupId, String name, String inviteCode, Instant expiresAt) {
}
