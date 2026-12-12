package yooze.withme.domain.group.controller.docs;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import yooze.withme.common.response.ApiResponse;
import yooze.withme.domain.group.dto.response.GroupInviteResponse;
import yooze.withme.domain.group.dto.response.GroupJoinResponse;

@Tag(name = "모임 초대")
@SecurityRequirement(name = "bearerAuth")
public interface GroupInviteControllerDocs {

    @Operation(summary = "모임 초대 코드 발급", description = "운영자가 7일간 사용할 수 있는 초대 코드를 발급한다. 이전 코드는 무효화된다.")
    @PostMapping("/groups/{groupId}/invites")
    ResponseEntity<ApiResponse<GroupInviteResponse>> createGroupInvite(
            @Parameter(hidden = true) UserDetails userDetails, @PathVariable Long groupId);

    @Operation(summary = "모임 초대 조회", description = "로그인한 사용자가 참여 확인에 필요한 모임 이름과 초대 만료 시각을 조회한다.")
    @GetMapping("/group-invites/{inviteCode}")
    ResponseEntity<ApiResponse<GroupInviteResponse>> getGroupInvite(@PathVariable String inviteCode);

    @Operation(summary = "초대 코드로 모임 참여", description = "참여를 확인한 사용자를 일반 멤버로 등록한다. 기존 활성 멤버는 현재 직책을 반환한다.")
    @PostMapping("/group-invites/{inviteCode}/join")
    ResponseEntity<ApiResponse<GroupJoinResponse>> joinGroup(
            @Parameter(hidden = true) UserDetails userDetails, @PathVariable String inviteCode);
}
