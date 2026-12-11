package yooze.withme.domain.todo.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record UpdateTodoDateRequest(
        @NotNull(message = "todo ID는 필수입니다.")
        Long todoId,

        @NotNull(message = "마감일은 필수입니다.")
        LocalDate dueDate,

        /** 마감 시간 (null이면 종일로 변경) */
        LocalTime dueTime
) {

    public UpdateTodoDateRequest(Long todoId, LocalDate dueDate) {
        this(todoId, dueDate, null);
    }
}
