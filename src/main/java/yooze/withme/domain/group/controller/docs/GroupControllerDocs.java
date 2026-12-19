package yooze.withme.domain.group.controller.docs;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import yooze.withme.common.response.ApiResponse;
import yooze.withme.domain.group.dto.request.CreateGroupRequest;
import yooze.withme.domain.group.dto.request.DelegateOwnerRequest;
import yooze.withme.domain.group.dto.response.GroupDetailResponse;
import yooze.withme.domain.group.dto.response.GroupRoundResponse;

@Tag(name = "Group", description = "모임 생성/조회 API")
public interface GroupControllerDocs {

    @Operation(summary = "모임 생성", description = "모임과 기본 장소, 최초 회차를 생성하고 생성자를 운영자(OWNER)로 등록한다.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "모임 생성 성공")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "요청값이 올바르지 않음")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    ResponseEntity<ApiResponse<GroupDetailResponse>> createGroup(
            @Parameter(hidden = true) UserDetails userDetails,
            @Valid @RequestBody CreateGroupRequest request
    );

    @Operation(summary = "모임 상세 조회", description = "모임 ID로 모임의 상세 정보를 조회한다.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "모임 상세 조회 성공")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "존재하지 않는 모임")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{groupId}")
    ResponseEntity<ApiResponse<GroupDetailResponse>> getGroupDetail(@PathVariable Long groupId);

    @Operation(summary = "모임 내 회차 목록 조회", description = "활성 멤버에게 회차 목록, 참석 집계와 본인 응답을 반환한다. 회차는 날짜와 시작 시간 순으로 정렬한다. 종료 시간이 없는 회차는 시작 후 UNKNOWN으로 표시한다.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "회차 목록 조회 성공")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "비활성 멤버")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "존재하지 않는 모임 또는 모임에 속하지 않은 사용자")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{groupId}/group-rounds")
    ResponseEntity<ApiResponse<List<GroupRoundResponse>>> getGroupRounds(
            @Parameter(hidden = true) UserDetails userDetails,
            @PathVariable Long groupId
    );


    @Operation(summary = "모임장 위임", description = "모임장(OWNER)이 다른 활동 멤버에게 모임장을 넘긴다. 기존 모임장은 일반 멤버가 된다.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "모임장 위임 성공")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "위임 대상이 모임 멤버가 아님")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "요청자가 모임장이 아님")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "존재하지 않는 모임")
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{groupId}/owner")
    ResponseEntity<ApiResponse<Void>> updateGroupOwner(
            @Parameter(hidden = true) UserDetails userDetails,
            @PathVariable Long groupId,
            @Valid @RequestBody DelegateOwnerRequest request
    );
}
