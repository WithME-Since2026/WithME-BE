package yooze.withme.domain.group.dto.response;

import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.enums.AttendanceStatus;

public record AttendanceResponse(
        Long memberId,
        Long userId,
        AttendanceStatus attendanceStatus,
        String absenceReason,
        String nickname
) {

    public static AttendanceResponse from(Long memberId, Long userId, String nickname, GroupResponse response) {
        if (response == null) {
            return new AttendanceResponse(memberId, userId, AttendanceStatus.PENDING, null, nickname);
        }
        return new AttendanceResponse(memberId, userId, response.getAttendanceStatus(),
                response.getAbsenceReason(), nickname);
    }
}
