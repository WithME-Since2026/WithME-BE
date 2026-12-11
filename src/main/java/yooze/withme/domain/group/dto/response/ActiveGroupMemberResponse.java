package yooze.withme.domain.group.dto.response;

import yooze.withme.domain.group.enums.GroupMemberPosition;

/** 활성 멤버 조회용 사용자 정보. */
public record ActiveGroupMemberResponse(Long memberId, Long userId, String nickname, GroupMemberPosition position) {}
