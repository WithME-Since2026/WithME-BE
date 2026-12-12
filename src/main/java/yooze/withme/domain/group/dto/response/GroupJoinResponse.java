package yooze.withme.domain.group.dto.response;

import yooze.withme.domain.group.enums.GroupMemberPosition;

public record GroupJoinResponse(Long groupId, GroupMemberPosition position) {
}
