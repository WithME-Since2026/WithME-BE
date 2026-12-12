package yooze.withme.domain.group.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import yooze.withme.domain.group.entity.Group;
import yooze.withme.domain.group.entity.GroupInvite;
import yooze.withme.domain.group.entity.GroupMember;
import yooze.withme.domain.group.entity.GroupResponse;
import yooze.withme.domain.group.entity.GroupRound;
import yooze.withme.domain.group.enums.AttendanceStatus;

@Repository
@RequiredArgsConstructor
public class GroupInviteRepository {

    private final EntityManager entityManager;

    public Optional<Group> findGroup(Long groupId) {
        return Optional.ofNullable(entityManager.find(Group.class, groupId));
    }

    public Optional<Group> findGroupForUpdate(Long groupId) {
        return Optional.ofNullable(entityManager.find(Group.class, groupId, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<GroupInvite> findByGroupId(Long groupId) {
        return Optional.ofNullable(entityManager.find(GroupInvite.class, groupId));
    }

    public Optional<Long> findGroupIdByCode(String code) {
        return entityManager.createQuery("select i.groupId from GroupInvite i where i.code = :code", Long.class)
                .setParameter("code", code).getResultList().stream().findFirst();
    }

    public Optional<GroupMember> findMember(Long groupId, Long userId) {
        return entityManager.createQuery("""
                select m from GroupMember m where m.group.id = :groupId and m.userId = :userId
                """, GroupMember.class)
                .setParameter("groupId", groupId)
                .setParameter("userId", userId)
                .getResultList().stream().findFirst();
    }

    public void save(GroupInvite invite) {
        entityManager.persist(invite);
    }

    public void saveMemberWithResponses(GroupMember member) {
        entityManager.persist(member);
        entityManager.createQuery("select r from GroupRound r where r.group.id = :groupId", GroupRound.class)
                .setParameter("groupId", member.getGroup().getId())
                .getResultList()
                .forEach(round -> entityManager.persist(GroupResponse.builder()
                        .groupRound(round)
                        .member(member)
                        .attendanceStatus(AttendanceStatus.PENDING)
                        .build()));
    }
}
