package yooze.withme.domain.group.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.entity.GroupRound;
import yooze.withme.domain.group.enums.GroupMemberStatus;
import yooze.withme.domain.group.repository.projection.ActiveGroupMember;

public interface GroupRoundQueryRepository extends Repository<GroupRound, Long> {

    @Query("""
            select new yooze.withme.domain.group.repository.projection.ActiveGroupMember(
                m.id, m.userId, u.nickname, m.position, m.joinedAt)
            from GroupMember m join User u on u.userId = m.userId
            where m.group.id = :groupId and m.status = :status and u.deletedAt is null
            order by m.id
            """)
    List<ActiveGroupMember> getActiveMembers(Long groupId, GroupMemberStatus status);

    @Query("""
            select r from GroupRound r where r.group.id = :groupId
            order by r.roundDate, r.roundTime, r.id
            """)
    List<GroupRound> getRounds(Long groupId);

    @Query("""
            select r from GroupResponse r join fetch r.member m join fetch r.groupRound gr
            join User u on u.userId = m.userId
            where gr.group.id = :groupId and m.status = :status and u.deletedAt is null
            """)
    List<GroupResponse> getResponses(Long groupId, GroupMemberStatus status);
}
