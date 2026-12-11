package yooze.withme.domain.group.converter;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Component;
import yooze.withme.domain.group.dto.response.ActiveGroupMemberResponse;
import yooze.withme.domain.group.dto.response.AttendanceResponse;
import yooze.withme.domain.group.dto.response.GroupRoundResponse;
import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.entity.GroupRound;
import yooze.withme.domain.group.enums.AttendanceStatus;

@Component
public class GroupRoundConverter {

    /** 응답 행이 없는 활성 멤버도 미응답으로 집계한다. */
    public GroupRoundResponse toRoundResponse(GroupRound round, List<GroupResponse> responses,
            int memberCount, Long userId, LocalDateTime now) {
        long attend = responses.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.ATTEND).count();
        long absent = responses.stream().filter(r -> r.getAttendanceStatus() == AttendanceStatus.ABSENT).count();
        AttendanceStatus mine = responses.stream().filter(r -> r.getMember().getUserId().equals(userId))
                .map(GroupResponse::getAttendanceStatus).findFirst().orElse(AttendanceStatus.PENDING);
        return GroupRoundResponse.from(round, now, attend, absent, memberCount - attend - absent, mine);
    }

    /** 운영자 명단은 이름과 본래 응답 상태를 포함하고 미응답 행이 없으면 PENDING으로 표시한다. */
    public AttendanceResponse toAttendanceResponse(ActiveGroupMemberResponse member, List<GroupResponse> responses) {
        return responses.stream().filter(r -> r.getMember().getId().equals(member.memberId()))
                .map(r -> new AttendanceResponse(member.memberId(), member.userId(), r.getAttendanceStatus(),
                        r.getAbsenceReason(), member.nickname()))
                .findFirst().orElse(new AttendanceResponse(member.memberId(), member.userId(),
                        AttendanceStatus.PENDING, null, member.nickname()));
    }
}
