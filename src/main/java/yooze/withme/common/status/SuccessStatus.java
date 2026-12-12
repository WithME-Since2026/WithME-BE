package yooze.withme.common.status;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import yooze.withme.common.base.BaseStatus;


@Getter
@AllArgsConstructor
public enum SuccessStatus implements BaseStatus {

    SUCCESS_200("COMM_200", HttpStatus.OK, "요청을 성공했습니다."),
    SUCCESS_201("COMM_201", HttpStatus.CREATED, "요청을 생성했습니다."),
    SUCCESS_204("COMM_204", HttpStatus.NO_CONTENT, "요청을 성공했습니다."),

    /**
     * Auth
     */
    LOGIN_SUCCESS("AUTH_200", HttpStatus.OK, "로그인 성공"),
    LOGOUT_SUCCESS("AUTH_200", HttpStatus.OK, "로그아웃 성공"),
    SEND_CODE_SUCCESS("AUTH_200", HttpStatus.OK, "인증코드 발송 성공"),
    FIND_ID_SUCCESS("AUTH_200", HttpStatus.OK, "아이디 찾기 성공"),
    RESET_PASSWORD_SUCCESS("AUTH_200", HttpStatus.OK, "비밀번호 재설정 성공"),
    CREATE_USER_SUCCESS("AUTH_201", HttpStatus.CREATED, "회원가입 성공"),
    UPDATE_PASSWORD_SUCCESS("AUTH_204", HttpStatus.OK, "비밀번호 변경 성공"),
    CREATE_TOKEN_SUCCESS("AUTH_200", HttpStatus.OK, "토큰 재발급 성공"),
    KAKAO_LOGIN_SUCCESS("AUTH_200", HttpStatus.OK, "카카오 로그인 성공"),
    RESTORE_USER_SUCCESS("AUTH_200", HttpStatus.OK, "계정 복구 성공"),

    /**
     * CATEGORY
     */
    CREATE_CATEGORY_SUCCESS("CATEGORY_201", HttpStatus.CREATED, "카테고리 생성 성공"),
    UPDATE_CATEGORY_SUCCESS("CATEGORY_200", HttpStatus.OK, "카테고리 수정 성공"),
    GET_CATEGORIES_SUCCESS("CATEGORY_200", HttpStatus.OK, "카테고리 목록 조회 성공"),
    DELETE_CATEGORY_SUCCESS("CATEGORY_200", HttpStatus.OK, "카테고리 삭제 성공"),

    /**
     * TODO
     */
    CREATE_TODO_SUCCESS("TODO_201", HttpStatus.CREATED, "todo 생성 성공"),
    GET_TODOS_SUCCESS("TODO_200", HttpStatus.OK, "todo 목록 조회 성공"),
    UPDATE_TODO_SUCCESS("TODO_200", HttpStatus.OK, "todo 수정 성공"),
    UPDATE_TODO_DATE_SUCCESS("TODO_200", HttpStatus.OK, "todo 날짜 수정 성공"),
    DELETE_TODO_SUCCESS("TODO_204", HttpStatus.NO_CONTENT, "todo 삭제 성공"),
    UPDATE_TODO_OCCURRENCE_SUCCESS("TODO_200", HttpStatus.OK, "todo 회차 수정 성공"),
    DELETE_TODO_OCCURRENCE_SUCCESS("TODO_200", HttpStatus.OK, "todo 회차 삭제 성공"),
    COMPLETE_TODO_SUCCESS("TODO_200", HttpStatus.OK, "todo 완료 처리 성공"),

    /**
     * Schedule
     */
    CREATE_SCHEDULE_SUCCESS("SCHEDULE_201", HttpStatus.CREATED, "일정 생성 성공"),
    GET_SCHEDULE_SUCCESS("SCHEDULE_200", HttpStatus.OK, "일정 조회 성공"),
    UPDATE_SCHEDULE_SUCCESS("SCHEDULE_200", HttpStatus.OK, "일정 수정 성공"),
    DELETE_SCHEDULE_SUCCESS("SCHEDULE_200", HttpStatus.OK, "일정 삭제 성공"),
    UPDATE_OCCURRENCE_SUCCESS("SCHEDULE_200", HttpStatus.OK, "일정 회차 수정 성공"),
    DELETE_OCCURRENCE_SUCCESS("SCHEDULE_200", HttpStatus.OK, "일정 회차 삭제 성공"),
    SYNC_HOLIDAY_SUCCESS("HOLIDAY_200", HttpStatus.OK, "공휴일 동기화 성공"),
    GET_CALENDAR_SUCCESS("CALENDAR_200", HttpStatus.OK, "캘린더 조회 성공"),

    /**
     * User
     */
    GET_PROFILE_SUCCESS("USER_200", HttpStatus.OK, "프로필 조회 성공"),
    GET_NOTIFICATION_SUCCESS("USER_200", HttpStatus.OK, "알림 설정 조회 성공"),
    UPDATE_NOTIFICATION_SUCCESS("USER_200", HttpStatus.OK, "알림 설정 수정 성공"),
    GET_ATTENDANCE_SUCCESS("USER_200", HttpStatus.OK, "참여율 조회 성공"),
    GET_MY_GROUPS_SUCCESS("USER_200", HttpStatus.OK, "참여 모임 목록 조회 성공"),
    DELETE_USER_SUCCESS("USER_200", HttpStatus.OK, "회원 탈퇴 성공"),
    UPDATE_PROFILE_IMAGE_SUCCESS("USER_200", HttpStatus.OK, "프로필 이미지 변경 성공"),
    DELETE_PROFILE_IMAGE_SUCCESS("USER_200", HttpStatus.OK, "프로필 이미지 삭제 성공"),
    GET_WEEKLY_ATTENDANCE_SUCCESS("USER_200", HttpStatus.OK, "주차별 참석률 조회 성공"),

    /**
     * Notification
     */
    GET_NOTIFICATIONS_SUCCESS("NOTIFICATION_200", HttpStatus.OK, "알림 목록 조회 성공"),
    GET_UNREAD_COUNT_SUCCESS("NOTIFICATION_200", HttpStatus.OK, "안읽은 알림 수 조회 성공"),
    MARK_AS_READ_SUCCESS("NOTIFICATION_200", HttpStatus.OK, "알림 읽음 처리 성공"),
    REGISTER_FCM_TOKEN_SUCCESS("NOTIFICATION_200", HttpStatus.OK, "FCM 토큰 등록 성공"),

    /**
     * Group
     */
    CREATE_GROUP_INVITE_SUCCESS("GROUP_201", HttpStatus.CREATED, "모임 초대 코드 발급 성공"),
    GET_GROUP_INVITE_SUCCESS("GROUP_200", HttpStatus.OK, "모임 초대 조회 성공"),
    JOIN_GROUP_SUCCESS("GROUP_200", HttpStatus.OK, "모임 참여 성공"),
    CREATE_GROUP_SUCCESS("GROUP_201", HttpStatus.CREATED, "모임 생성 성공"),
    GET_GROUP_SUCCESS("GROUP_200", HttpStatus.OK, "모임 상세 조회 성공"),
    GET_GROUP_ROUNDS_SUCCESS("GROUP_200", HttpStatus.OK, "모임 회차 목록 조회 성공"),
    RESCHEDULE_GROUP_ROUND_SUCCESS("GROUP_200", HttpStatus.OK, "모임 일정 변경 성공"),
    GET_GROUP_RESPONSES_SUCCESS("GROUP_200", HttpStatus.OK, "참석 현황 조회 성공"),
    SUBMIT_GROUP_RESPONSE_SUCCESS("GROUP_200", HttpStatus.OK, "참석 응답 제출 성공"),
    UPDATE_GROUP_OWNER_SUCCESS("GROUP_200", HttpStatus.OK, "모임장 위임 성공");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
