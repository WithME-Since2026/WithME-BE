package yooze.withme.domain.group.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import yooze.withme.domain.group.enums.GroupRoundStatus;
import yooze.withme.domain.group.enums.AttendanceStatus;
import yooze.withme.domain.group.entity.GroupRound;

public record GroupRoundResponse(
        Long roundId,
        LocalDate roundDate,
        LocalTime roundTime,
        String roundLocationName,
        String roundLocationAddress,
        boolean roundChanged,
        LocalDate roundPrevDate,
        LocalTime roundPrevTime,
        String roundLocationPrevName,
        String roundLocationPrevAddress,
        int roundNumber,
        LocalTime roundEndTime,
        GroupRoundStatus roundStatus,
        Long attendCount,
        Long absentCount,
        Long pendingCount,
        AttendanceStatus myAttendanceStatus
) {

    public static GroupRoundResponse from(GroupRound round) {
        return from(round, LocalDateTime.now(ZoneId.of("Asia/Seoul")), null, null, null, null);
    }

    /** 회차 정보와 로그인 사용자 기준 집계를 응답으로 변환한다. */
    public static GroupRoundResponse from(GroupRound round, LocalDateTime now,
            Long attendCount, Long absentCount, Long pendingCount, AttendanceStatus myStatus) {
        return new GroupRoundResponse(
                round.getId(),
                round.getRoundDate(),
                round.getRoundTime(),
                round.getRoundLocationName(),
                round.getRoundLocationAddress(),
                round.isRoundChanged(),
                round.getRoundPrevDate(),
                round.getRoundPrevTime(),
                round.getRoundLocationPrevName(),
                round.getRoundLocationPrevAddress(),
                round.getRoundNumber(),
                round.getRoundEndTime(),
                GroupRoundStatus.from(round.getRoundDate(), round.getRoundTime(), round.getRoundEndTime(), now),
                attendCount, absentCount, pendingCount, myStatus
        );
    }
}
