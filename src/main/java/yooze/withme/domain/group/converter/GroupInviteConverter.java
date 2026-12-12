package yooze.withme.domain.group.converter;

import org.springframework.stereotype.Component;
import yooze.withme.domain.group.dto.response.GroupInviteResponse;
import yooze.withme.domain.group.dto.response.GroupJoinResponse;
import yooze.withme.domain.group.entity.Group;
import yooze.withme.domain.group.entity.GroupInvite;
import yooze.withme.domain.group.entity.GroupMember;

@Component
public class GroupInviteConverter {

    public GroupInviteResponse toInviteResponse(Group group, GroupInvite invite) {
        return new GroupInviteResponse(group.getId(), group.getName(), invite.getCode(), invite.getExpiresAt());
    }

    public GroupJoinResponse toJoinResponse(GroupMember member) {
        return new GroupJoinResponse(member.getGroup().getId(), member.getPosition());
    }
}
