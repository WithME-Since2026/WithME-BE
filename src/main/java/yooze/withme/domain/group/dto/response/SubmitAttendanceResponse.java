package yooze.withme.domain.group.dto.response;

import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.enums.AttendanceStatus;

public record SubmitAttendanceResponse(Long memberId, Long userId, AttendanceStatus attendanceStatus, String absenceReason) {

    public static SubmitAttendanceResponse from(GroupResponse response) {
        return new SubmitAttendanceResponse(response.getMember().getId(), response.getMember().getUserId(),
                response.getAttendanceStatus(), response.getAbsenceReason());
    }
}
