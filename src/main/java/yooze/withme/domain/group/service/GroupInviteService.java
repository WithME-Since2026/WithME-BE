package yooze.withme.domain.group.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yooze.withme.common.exception.GeneralException;
import yooze.withme.common.status.ErrorStatus;
import yooze.withme.domain.group.converter.GroupInviteConverter;
import yooze.withme.domain.group.dto.response.GroupInviteResponse;
import yooze.withme.domain.group.dto.response.GroupJoinResponse;
import yooze.withme.domain.group.entity.Group;
import yooze.withme.domain.group.entity.GroupInvite;
import yooze.withme.domain.group.entity.GroupMember;
import yooze.withme.domain.group.enums.GroupMemberPosition;
import yooze.withme.domain.group.enums.GroupMemberStatus;
import yooze.withme.domain.group.repository.GroupInviteRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class GroupInviteService {

    private static final long INVITE_VALIDITY_DAYS = 7;

    private final GroupInviteRepository groupInviteRepository;
    private final GroupInviteConverter groupInviteConverter;

    /** 운영자가 새 코드를 발급하면 이전 코드는 무효화된다. */
    public GroupInviteResponse createGroupInvite(Long userId, Long groupId) {
        Group group = groupInviteRepository.findGroupForUpdate(groupId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_NOT_FOUND));
        if (groupInviteRepository.findMember(groupId, userId).filter(GroupMember::manager).isEmpty()) {
            throw new GeneralException(ErrorStatus.GROUP_MEMBER_FORBIDDEN);
        }

        String code = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plus(INVITE_VALIDITY_DAYS, ChronoUnit.DAYS);
        GroupInvite invite = groupInviteRepository.findByGroupId(groupId).orElse(null);
        if (invite == null) {
            invite = new GroupInvite(groupId, code, expiresAt);
            groupInviteRepository.save(invite);
        } else {
            invite.renew(code, expiresAt);
        }
        return groupInviteConverter.toInviteResponse(group, invite);
    }

    /** 참여 확인 화면에 표시할 모임 정보를 조회한다. */
    @Transactional(readOnly = true)
    public GroupInviteResponse getGroupInvite(String inviteCode) {
        Long groupId = groupInviteRepository.findGroupIdByCode(inviteCode)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_INVITE_NOT_FOUND));
        GroupInvite invite = getValidInvite(groupId, inviteCode);
        Group group = groupInviteRepository.findGroup(groupId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_INVITE_NOT_FOUND));
        return groupInviteConverter.toInviteResponse(group, invite);
    }

    /** 초대를 확인한 사용자를 일반 멤버로 등록한다. */
    public GroupJoinResponse joinGroup(Long userId, String inviteCode) {
        Long groupId = groupInviteRepository.findGroupIdByCode(inviteCode)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_INVITE_NOT_FOUND));
        Group group = groupInviteRepository.findGroupForUpdate(groupId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_INVITE_NOT_FOUND));
        getValidInvite(groupId, inviteCode);

        GroupMember member = groupInviteRepository.findMember(groupId, userId).orElse(null);
        if (member != null) {
            if (member.getStatus() != GroupMemberStatus.ACTIVE) {
                throw new GeneralException(ErrorStatus.GROUP_MEMBER_INACTIVE);
            }
            return groupInviteConverter.toJoinResponse(member);
        }

        GroupMember newMember = GroupMember.builder()
                .group(group)
                .userId(userId)
                .position(GroupMemberPosition.MEMBER)
                .status(GroupMemberStatus.ACTIVE)
                .build();
        groupInviteRepository.saveMemberWithResponses(newMember);
        return groupInviteConverter.toJoinResponse(newMember);
    }

    /** 발급된 최신 코드인지 확인하고 만료 시각을 검사한다. */
    private GroupInvite getValidInvite(Long groupId, String inviteCode) {
        GroupInvite invite = groupInviteRepository.findByGroupId(groupId)
                .filter(value -> value.getCode().equals(inviteCode))
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_INVITE_NOT_FOUND));
        if (!Instant.now().isBefore(invite.getExpiresAt())) {
            throw new GeneralException(ErrorStatus.GROUP_INVITE_EXPIRED);
        }
        return invite;
    }
}
