package yooze.withme.domain.group.repository;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import yooze.withme.domain.group.dto.response.ActiveGroupMemberResponse;
import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.entity.GroupRound;
import yooze.withme.domain.group.enums.GroupMemberStatus;

@Repository
@RequiredArgsConstructor
public class GroupRoundQueryRepository {

    private final EntityManager entityManager;

    /** 탈퇴 계정과 비활성 멤버를 제외한 사용자 정보를 한 번에 조회한다. */
    public List<ActiveGroupMemberResponse> getActiveMembers(Long groupId) {
        return entityManager.createQuery("""
                select new yooze.withme.domain.group.dto.response.ActiveGroupMemberResponse(
                    m.id, m.userId, u.nickname, m.position)
                from GroupMember m join User u on u.userId = m.userId
                where m.group.id = :groupId and m.status = :status and u.deletedAt is null
                order by m.id
                """, ActiveGroupMemberResponse.class)
                .setParameter("groupId", groupId).setParameter("status", GroupMemberStatus.ACTIVE).getResultList();
    }

    /** 날짜·시작 시간·ID 순으로 회차를 조회한다. 번호는 정렬과 독립적으로 유지된다. */
    public List<GroupRound> getRounds(Long groupId) {
        return entityManager.createQuery("""
                select r from GroupRound r where r.group.id = :groupId
                order by r.roundDate, r.roundTime, r.id
                """, GroupRound.class).setParameter("groupId", groupId).getResultList();
    }

    /** 활성 멤버의 모든 회차 응답을 한 번에 조회한다. */
    public List<GroupResponse> getResponses(Long groupId) {
        return entityManager.createQuery("""
                select r from GroupResponse r join fetch r.member m join fetch r.groupRound gr
                join User u on u.userId = m.userId
                where gr.group.id = :groupId and m.status = :status and u.deletedAt is null
                """, GroupResponse.class).setParameter("groupId", groupId)
                .setParameter("status", GroupMemberStatus.ACTIVE).getResultList();
    }

    /** 회차로 소속 모임을 확인한다. */
    public Optional<GroupRound> getRound(Long roundId) {
        return entityManager.createQuery("select r from GroupRound r where r.id = :roundId", GroupRound.class)
                .setParameter("roundId", roundId).getResultStream().findFirst();
    }
}
