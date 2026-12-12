package yooze.withme.domain.group.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import yooze.withme.common.response.ApiResponse;
import yooze.withme.common.status.SuccessStatus;
import yooze.withme.domain.group.controller.docs.GroupInviteControllerDocs;
import yooze.withme.domain.group.dto.response.GroupInviteResponse;
import yooze.withme.domain.group.dto.response.GroupJoinResponse;
import yooze.withme.domain.group.service.GroupInviteService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GroupInviteController implements GroupInviteControllerDocs {

    private final GroupInviteService groupInviteService;

    @Override
    public ResponseEntity<ApiResponse<GroupInviteResponse>> createGroupInvite(
            @AuthenticationPrincipal UserDetails userDetails, Long groupId
    ) {
        return ApiResponse.success(SuccessStatus.CREATE_GROUP_INVITE_SUCCESS,
                groupInviteService.createGroupInvite(Long.parseLong(userDetails.getUsername()), groupId));
    }

    @Override
    public ResponseEntity<ApiResponse<GroupInviteResponse>> getGroupInvite(String inviteCode) {
        return ApiResponse.success(SuccessStatus.GET_GROUP_INVITE_SUCCESS,
                groupInviteService.getGroupInvite(inviteCode));
    }

    @Override
    public ResponseEntity<ApiResponse<GroupJoinResponse>> joinGroup(
            @AuthenticationPrincipal UserDetails userDetails, String inviteCode
    ) {
        return ApiResponse.success(SuccessStatus.JOIN_GROUP_SUCCESS,
                groupInviteService.joinGroup(Long.parseLong(userDetails.getUsername()), inviteCode));
    }
}
