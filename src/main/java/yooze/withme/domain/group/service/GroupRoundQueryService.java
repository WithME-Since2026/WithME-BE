package yooze.withme.domain.group.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yooze.withme.common.exception.GeneralException;
import yooze.withme.common.status.ErrorStatus;
import yooze.withme.domain.group.converter.GroupRoundConverter;
import yooze.withme.domain.group.dto.response.ActiveGroupMemberResponse;
import yooze.withme.domain.group.dto.response.AttendanceResponse;
import yooze.withme.domain.group.dto.response.GroupRoundResponse;
import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.entity.GroupRound;
import yooze.withme.domain.group.enums.GroupMemberPosition;
import yooze.withme.domain.group.repository.GroupRoundQueryRepository;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class GroupRoundQueryService {

    private final GroupRoundQueryRepository groupRoundQueryRepository;
    private final GroupRoundConverter groupRoundConverter;

    /** 활성 멤버에게 전체 집계와 본인 상태만 제공한다. 다른 멤버의 개별 응답은 포함하지 않는다. */
    public List<GroupRoundResponse> getGroupRounds(Long userId, Long groupId) {
        List<ActiveGroupMemberResponse> members = groupRoundQueryRepository.getActiveMembers(groupId);
        if (members.stream().noneMatch(m -> m.userId().equals(userId))) {
            throw new GeneralException(ErrorStatus.GROUP_MEMBER_NOT_FOUND);
        }
        List<GroupRound> rounds = groupRoundQueryRepository.getRounds(groupId);
        Map<Long, List<GroupResponse>> responses = groupRoundQueryRepository.getResponses(groupId).stream()
                .collect(Collectors.groupingBy(r -> r.getGroupRound().getId()));
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        return rounds.stream().map(round -> groupRoundConverter.toRoundResponse(round,
                responses.getOrDefault(round.getId(), List.of()), members.size(), userId, now)).toList();
    }

    /** 개별 참석 상태·불참 사유·이름이 있는 명단은 활성 운영자에게만 제공한다. */
    public List<AttendanceResponse> getGroupResponses(Long userId, Long roundId) {
        GroupRound round = groupRoundQueryRepository.getRound(roundId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_ROUND_NOT_FOUND));
        Long groupId = round.getGroup().getId();
        List<ActiveGroupMemberResponse> members = groupRoundQueryRepository.getActiveMembers(groupId);
        ActiveGroupMemberResponse caller = members.stream().filter(m -> m.userId().equals(userId)).findFirst()
                .orElseThrow(() -> new GeneralException(ErrorStatus.GROUP_MEMBER_NOT_FOUND));
        if (caller.position() != GroupMemberPosition.OWNER && caller.position() != GroupMemberPosition.CO_OWNER) {
            throw new GeneralException(ErrorStatus.GROUP_MEMBER_FORBIDDEN);
        }
        List<GroupResponse> responses = groupRoundQueryRepository.getResponses(groupId).stream()
                .filter(r -> r.getGroupRound().getId().equals(roundId)).toList();
        return members.stream().map(m -> groupRoundConverter.toAttendanceResponse(m, responses)).toList();
    }
}
