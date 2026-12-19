package yooze.withme.domain.group.service;

import static yooze.withme.domain.group.GroupTime.KST;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yooze.withme.common.exception.GeneralException;
import yooze.withme.common.status.ErrorStatus;
import yooze.withme.domain.group.entity.GroupMember;
import yooze.withme.domain.group.repository.projection.ActiveGroupMember;
import yooze.withme.domain.group.dto.response.AttendanceResponse;
import yooze.withme.domain.group.dto.response.GroupRoundResponse;
import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.entity.GroupRound;
import yooze.withme.domain.group.enums.AttendanceStatus;
import yooze.withme.domain.group.enums.GroupMemberStatus;
import yooze.withme.domain.group.repository.GroupMemberRepository;
import yooze.withme.domain.group.repository.GroupRepository;
import yooze.withme.domain.group.repository.GroupRoundRepository;
import yooze.withme.domain.group.repository.GroupRoundQueryRepository;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GroupRoundQueryService {

    private final GroupRoundQueryRepository groupRoundQueryRepository;
    private final GroupRepository groupRepository;
    private final GroupRoundRepository groupRoundRepository;
    private final GroupMemberRepository groupMemberRepository;

    /** 활성 멤버에게 전체 집계와 본인 상태만 제공한다. 다른 멤버의 개별 응답은 포함하지 않는다. */
    public List<GroupRoundResponse> getGroupRounds(Long userId, Long groupId) {
        List<ActiveGroupMember> members = groupRoundQueryRepository.getActiveMembers(groupId, GroupMemberStatus.ACTIVE);
        if (!groupRepository.existsById(groupId)) {
            throw new GeneralException(ErrorStatus.GROUP_NOT_FOUND);
        }
        getActiveMember(groupId, userId, members);
        List<GroupRound> rounds = groupRoundQueryRepository.getRounds(groupId);
        Map<Long, List<GroupResponse>> responses = groupRoundQueryRepository.getResponses(groupId, GroupMemberStatus.ACTIVE).stream()
                .collect(Collectors.groupingBy(r -> r.getGroupRound().getId()));
        LocalDateTime now = LocalDateTime.now(KST);
        return rounds.stream().map(round -> {
            List<GroupResponse> roundResponses = responses.getOrDefault(round.getId(), List.of());
            long attend = roundResponses.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.ATTEND).count();
            long absent = roundResponses.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.ABSENT).count();
            AttendanceStatus mine = roundResponses.stream().filter(r -> r.getMember().getUserId().equals(userId))
                    .map(GroupResponse::getAttendanceStatus).findFirst().orElse(AttendanceStatus.PENDING);
            LocalDateTime roundStart = round.getRoundDate().atTime(round.getRoundTime());
            var respondedMemberIds = roundResponses.stream()
                    .map(response -> response.getMember().getId()).collect(Collectors.toSet());
            long pending = roundResponses.size() - attend - absent
                    + members.stream().filter(member -> !respondedMemberIds.contains(member.memberId()))
                            .filter(member -> member.joinedAt() == null || !member.joinedAt().isAfter(roundStart))
                            .count();
            return GroupRoundResponse.from(round, now, attend, absent, pending, mine);
        }).toList();
    }

    /** 개별 참석 상태·불참 사유·이름이 있는 명단은 활성 운영자에게만 제공한다. */
    public List<AttendanceResponse> getGroupResponses(Long userId, Long roundId) {
        GroupRound round = groupRoundRepository.findById(roundId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_ROUND_NOT_FOUND));
        Long groupId = round.getGroup().getId();
        List<ActiveGroupMember> members = groupRoundQueryRepository.getActiveMembers(groupId, GroupMemberStatus.ACTIVE);
        if (!getActiveMember(groupId, userId, members).manager()) {
            throw new GeneralException(ErrorStatus.GROUP_MEMBER_FORBIDDEN);
        }
        Map<Long, GroupResponse> responses = groupRoundQueryRepository.getResponses(groupId, GroupMemberStatus.ACTIVE).stream()
                .filter(response -> response.getGroupRound().getId().equals(roundId))
                .collect(Collectors.toMap(response -> response.getMember().getId(), response -> response, (first, second) -> first));
        LocalDateTime roundStart = round.getRoundDate().atTime(round.getRoundTime());
        return members.stream()
                .filter(member -> responses.containsKey(member.memberId()) || member.joinedAt() == null
                        || !member.joinedAt().isAfter(roundStart))
                .map(member -> AttendanceResponse.from(
                member.memberId(), member.userId(), member.nickname(), responses.get(member.memberId()))).toList();
    }

    private GroupMember getActiveMember(Long groupId, Long userId, List<ActiveGroupMember> members) {
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_MEMBER_NOT_FOUND));
        if (members.stream().noneMatch(value -> value.userId().equals(userId))) {
            throw new GeneralException(ErrorStatus.GROUP_MEMBER_INACTIVE);
        }
        return member;
    }
}
