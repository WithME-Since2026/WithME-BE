package yooze.withme.domain.group.repository.projection;

import java.time.LocalDateTime;
import yooze.withme.domain.group.enums.GroupMemberPosition;

/** 활성 멤버 조회용 사용자 정보. */
public record ActiveGroupMember(Long memberId, Long userId, String nickname, GroupMemberPosition position, LocalDateTime joinedAt) {}
