package yooze.withme.domain.group.enums;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public enum GroupRoundStatus {
    SCHEDULED, IN_PROGRESS, COMPLETED, UNKNOWN;

    /** 시작·종료 경계로 상태를 판단하고 종료 시간이 없는 과거 데이터는 추정하지 않는다. */
    public static GroupRoundStatus from(LocalDate date, LocalTime start, LocalTime end, LocalDateTime now) {
        return from(date, start, date, end, now);
    }

    public static GroupRoundStatus from(LocalDate date, LocalTime start, LocalDate endDate, LocalTime end, LocalDateTime now) {
        if (now.isBefore(date.atTime(start))) {
            return SCHEDULED;
        }
        if (end == null) {
            return UNKNOWN;
        }
        if (!now.isBefore((endDate == null ? date : endDate).atTime(end))) {
            return COMPLETED;
        }
        return IN_PROGRESS;
    }
}
