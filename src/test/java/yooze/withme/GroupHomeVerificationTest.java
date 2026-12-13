package yooze.withme;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import yooze.withme.common.jwt.JwtTokenProvider;
import yooze.withme.domain.auth.entity.User;
import yooze.withme.domain.auth.repository.UserRepository;
import yooze.withme.domain.group.entity.*;
import yooze.withme.domain.group.enums.*;
import yooze.withme.domain.group.repository.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:group_home_verification;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.jpa.show-sql=false", "spring.jpa.properties.hibernate.globally_quoted_identifiers_skip_column_definitions=true"
})
@AutoConfigureMockMvc
class GroupHomeVerificationTest {
    @Autowired MockMvc mvc;
    @Autowired JwtTokenProvider jwt;
    @Autowired UserRepository users;
    @Autowired GroupRepository groups;
    @Autowired GroupMemberRepository members;
    @Autowired GroupRoundRepository rounds;
    @Autowired GroupResponseRepository responses;

    User user(String nickname) {
        return users.save(User.builder().email(UUID.randomUUID()+"@example.test").nickname(nickname).build());
    }
    Group group() {
        return groups.save(Group.builder().name("verification").intro("verification").startDate(LocalDate.now()).startTime(LocalTime.NOON).build());
    }
    GroupMember member(Group g, User u, GroupMemberPosition position, GroupMemberStatus status) {
        return members.save(GroupMember.builder().group(g).userId(u.getUserId()).position(position).status(status).build());
    }
    GroupRound round(Group g, int number, int days) {
        return rounds.save(GroupRound.builder().group(g).roundNumber(number).roundDate(LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(days))
                .roundTime(LocalTime.of(10,0)).roundEndTime(LocalTime.of(11,0)).roundLocationName("place").roundLocationAddress("address").build());
    }
    GroupResponse response(GroupRound r, GroupMember m, AttendanceStatus status) {
        return responses.save(GroupResponse.builder().groupRound(r).member(m).attendanceStatus(status)
                .absenceReason(status == AttendanceStatus.ABSENT ? "private reason" : null).build());
    }
    MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, User user) {
        return request.header("Authorization","Bearer "+jwt.generateAccessToken(user.getUserId()));
    }
    @Test void statusBoundariesUseKstCompatibleLocalTimesAndPreserveUnknownLegacyData() {
        LocalDate d=LocalDate.of(2026,11,5); LocalTime start=LocalTime.of(10,0),end=LocalTime.of(11,0);
        assertThat(GroupRoundStatus.from(d,start,end,d.atTime(9,59))).isEqualTo(GroupRoundStatus.SCHEDULED);
        assertThat(GroupRoundStatus.from(d,start,end,d.atTime(10,0))).isEqualTo(GroupRoundStatus.IN_PROGRESS);
        assertThat(GroupRoundStatus.from(d,start,end,d.atTime(10,59))).isEqualTo(GroupRoundStatus.IN_PROGRESS);
        assertThat(GroupRoundStatus.from(d,start,end,d.atTime(11,0))).isEqualTo(GroupRoundStatus.COMPLETED);
        assertThat(GroupRoundStatus.from(d,start,null,d.atTime(12,0))).isEqualTo(GroupRoundStatus.UNKNOWN);
    }
    @Test void memberCanSeeOnlyCountsAndOwnStateWhileInactiveAndDeletedAreExcluded() throws Exception {
        Group g=group(); GroupRound r=round(g,1,1);
        User owner=user("owner"); response(r,member(g,owner,GroupMemberPosition.OWNER,GroupMemberStatus.ACTIVE),AttendanceStatus.ATTEND);
        User absent=user("absent"); response(r,member(g,absent,GroupMemberPosition.MEMBER,GroupMemberStatus.ACTIVE),AttendanceStatus.ABSENT);
        User pending=user("pending"); response(r,member(g,pending,GroupMemberPosition.MEMBER,GroupMemberStatus.ACTIVE),AttendanceStatus.PENDING);
        User me=user("me"); response(r,member(g,me,GroupMemberPosition.MEMBER,GroupMemberStatus.ACTIVE),AttendanceStatus.RERESPONSE);
        member(g,user("no-response"),GroupMemberPosition.MEMBER,GroupMemberStatus.ACTIVE);
        response(r,member(g,user("left"),GroupMemberPosition.MEMBER,GroupMemberStatus.LEFT),AttendanceStatus.ATTEND);
        response(r,member(g,user("inactive"),GroupMemberPosition.MEMBER,GroupMemberStatus.INACTIVE),AttendanceStatus.ABSENT);
        User deleted=user("deleted"); deleted.delete(); users.save(deleted);
        response(r,member(g,deleted,GroupMemberPosition.MEMBER,GroupMemberStatus.ACTIVE),AttendanceStatus.ATTEND);
        mvc.perform(as(get("/api/v1/groups/"+g.getId()+"/group-rounds"),me)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].attendCount").value(1)).andExpect(jsonPath("$.data[0].absentCount").value(1))
                .andExpect(jsonPath("$.data[0].pendingCount").value(3)).andExpect(jsonPath("$.data[0].myAttendanceStatus").value("RERESPONSE"))
                .andExpect(jsonPath("$.data[0].roundNumber").value(1)).andExpect(jsonPath("$.data[0].roundStatus").value("SCHEDULED"))
                .andExpect(jsonPath("$.data[0].absenceReason").doesNotExist()).andExpect(jsonPath("$.data[0].nickname").doesNotExist());
        mvc.perform(as(get("/api/v1/group-rounds/"+r.getId()+"/group-responses"),me)).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/v1/group-rounds/"+r.getId()+"/group-responses"),owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(5)).andExpect(jsonPath("$.data[0].nickname").value("owner"))
                .andExpect(jsonPath("$.data[4].attendanceStatus").value("PENDING"));
    }
    @Test void pendingClearsReasonAndFreshReadImmediatelyReflectsChangedCounts() throws Exception {
        Group g=group(); GroupRound r=round(g,1,1); User me=user("me");
        GroupMember m=member(g,me,GroupMemberPosition.OWNER,GroupMemberStatus.ACTIVE);
        GroupResponse row=response(r,m,AttendanceStatus.ABSENT);
        mvc.perform(as(patch("/api/v1/group-rounds/"+r.getId()+"/group-responses"),me).contentType(MediaType.APPLICATION_JSON)
                .content("{\"attendanceStatus\":\"PENDING\",\"absenceReason\":\"ignored\"}")).andExpect(status().isOk());
        assertThat(responses.findById(row.getId()).orElseThrow().getAbsenceReason()).isNull();
        mvc.perform(as(get("/api/v1/groups/"+g.getId()+"/group-rounds"),me)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].absentCount").value(0)).andExpect(jsonPath("$.data[0].pendingCount").value(1))
                .andExpect(jsonPath("$.data[0].myAttendanceStatus").value("PENDING"));
        mvc.perform(as(patch("/api/v1/group-rounds/"+r.getId()+"/group-responses"),me).contentType(MediaType.APPLICATION_JSON)
                .content("{\"attendanceStatus\":\"RERESPONSE\"}")).andExpect(status().isBadRequest());
        assertThat(responses.findById(row.getId()).orElseThrow().getAttendanceStatus()).isEqualTo(AttendanceStatus.PENDING);
    }
    @Test void firstSubmissionCreatesMissingResponseAndRepeatedSubmissionDoesNotDuplicateIt() throws Exception {
        Group g=group(); GroupRound r=round(g,1,1); User me=user("me");
        GroupMember m=member(g,me,GroupMemberPosition.MEMBER,GroupMemberStatus.ACTIVE);
        for(int i=0;i<2;i++) {
            mvc.perform(as(patch("/api/v1/group-rounds/"+r.getId()+"/group-responses"),me).contentType(MediaType.APPLICATION_JSON)
                    .content("{\"attendanceStatus\":\"ATTEND\"}")).andExpect(status().isOk());
        }
        assertThat(responses.findAll().stream().filter(v -> v.getMember().getId().equals(m.getId()) && v.getGroupRound().getId().equals(r.getId())).count()).isEqualTo(1);
        mvc.perform(as(get("/api/v1/groups/"+g.getId()+"/group-rounds"),me)).andExpect(jsonPath("$.data[0].attendCount").value(1));
    }
    @Test void reschedulingReordersDatesButKeepsNumbers() throws Exception {
        Group g=group(); User owner=user("owner"); GroupMember m=member(g,owner,GroupMemberPosition.OWNER,GroupMemberStatus.ACTIVE);
        GroupRound first=round(g,1,1),second=round(g,2,2); response(first,m,AttendanceStatus.ATTEND);
        LocalDate newDate=LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(3);
        mvc.perform(as(patch("/api/v1/group-rounds/"+first.getId()+"/reschedule"),owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"roundDate\":\""+newDate+"\",\"roundTime\":\"12:00\",\"roundEndTime\":\"13:00\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.roundNumber").value(1));
        mvc.perform(as(get("/api/v1/groups/"+g.getId()+"/group-rounds"),owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].roundId").value(second.getId())).andExpect(jsonPath("$.data[0].roundNumber").value(2))
                .andExpect(jsonPath("$.data[1].roundNumber").value(1)).andExpect(jsonPath("$.data[1].myAttendanceStatus").value("RERESPONSE"));
    }
    @Test void invalidEndTimeIsRejectedWithoutChangingRound() throws Exception {
        Group g=group(); User owner=user("owner"); member(g,owner,GroupMemberPosition.OWNER,GroupMemberStatus.ACTIVE);
        GroupRound r=round(g,1,1);
        mvc.perform(as(patch("/api/v1/group-rounds/"+r.getId()+"/reschedule"),owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"roundDate\":\""+r.getRoundDate()+"\",\"roundTime\":\"12:00\",\"roundEndTime\":\"11:00\"}"))
                .andExpect(status().isBadRequest());
        assertThat(rounds.findById(r.getId()).orElseThrow().getRoundTime()).isEqualTo(LocalTime.of(10,0));
    }
    @Test void unrelatedInactiveAndUnauthenticatedCallersCannotReadRoundCounts() throws Exception {
        Group g=group(); round(g,1,1); User outside=user("outside"),left=user("left");
        member(g,left,GroupMemberPosition.OWNER,GroupMemberStatus.LEFT);
        mvc.perform(as(get("/api/v1/groups/"+g.getId()+"/group-rounds"),outside)).andExpect(status().isNotFound());
        mvc.perform(as(get("/api/v1/groups/"+g.getId()+"/group-rounds"),left)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/groups/"+g.getId()+"/group-rounds")).andExpect(status().isUnauthorized());
    }
    @Test void groupWithoutRoundsStillHasAnEmptyRoundList() throws Exception {
        Group g=group(); User me=user("me");member(g,me,GroupMemberPosition.OWNER,GroupMemberStatus.ACTIVE);
        mvc.perform(as(get("/api/v1/groups/"+g.getId()+"/group-rounds"),me)).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(0));
    }

    @Test
    void overnightRoundCompletesOnItsEndDate() {
        LocalDate startDate = LocalDate.of(2026, 12, 18);
        LocalDate endDate = startDate.plusDays(1);
        LocalTime startTime = LocalTime.of(22, 0);
        LocalTime endTime = LocalTime.of(1, 0);
        assertThat(GroupRoundStatus.from(startDate, startTime, endDate, endTime, endDate.atTime(0, 30)))
                .isEqualTo(GroupRoundStatus.IN_PROGRESS);
        assertThat(GroupRoundStatus.from(startDate, startTime, endDate, endTime, endDate.atTime(1, 0)))
                .isEqualTo(GroupRoundStatus.COMPLETED);
    }

    @Test
    void lateJoiningMemberDoesNotIncreasePastPendingCount() throws Exception {
        Group group = group();
        User owner = user("owner");
        member(group, owner, GroupMemberPosition.OWNER, GroupMemberStatus.ACTIVE);
        User newcomer = user("newcomer");
        members.save(GroupMember.builder().group(group).userId(newcomer.getUserId())
                .position(GroupMemberPosition.MEMBER).status(GroupMemberStatus.ACTIVE)
                .joinedAt(LocalDateTime.now(ZoneId.of("Asia/Seoul"))).build());
        round(group, 1, -1);
        round(group, 2, 1);
        mvc.perform(as(get("/api/v1/groups/" + group.getId() + "/group-rounds"), owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].pendingCount").value(1))
                .andExpect(jsonPath("$.data[1].pendingCount").value(2));
    }
}
