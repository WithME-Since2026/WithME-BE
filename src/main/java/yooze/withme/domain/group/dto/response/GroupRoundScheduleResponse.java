package yooze.withme.domain.group.dto.response;

import static yooze.withme.domain.group.GroupTime.KST;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import yooze.withme.domain.group.enums.GroupRoundStatus;
import yooze.withme.domain.group.entity.GroupRound;

public record GroupRoundScheduleResponse(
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
        LocalDate roundEndDate,
        LocalTime roundEndTime,
        GroupRoundStatus roundStatus
) {

    public static GroupRoundScheduleResponse from(GroupRound round) {
        LocalDateTime now = LocalDateTime.now(KST);
        return new GroupRoundScheduleResponse(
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
                round.getRoundEndDate(),
                round.getRoundEndTime(),
                GroupRoundStatus.from(round.getRoundDate(), round.getRoundTime(), round.getRoundEndDate(), round.getRoundEndTime(), now)
        );
    }
}
