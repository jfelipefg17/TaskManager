package team22.project.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team22.project.Model.TeamMembership;
import team22.project.Model.User;
import team22.project.Model.Team;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for TeamMembership entity.
 * Provides CRUD operations and custom queries for team membership management.
 */
@Repository
public interface TeamMembershipRepository extends JpaRepository<TeamMembership, Long> {

    /**
     * Finds membership by team and user.
     */
    Optional<TeamMembership> findByTeamAndUser(Team team, User user);

    /**
     * Finds membership by team ID and user ID.
     */
    Optional<TeamMembership> findByTeamIdAndUserId(Long teamId, Long userId);

    /**
     * Finds all memberships for a specific team.
     */
    List<TeamMembership> findByTeamOrderByJoinedAtAsc(Team team);

    /**
     * Finds all memberships for a specific team by ID.
     */
    List<TeamMembership> findByTeamIdOrderByJoinedAtAsc(Long teamId);

    /**
     * Finds all memberships for a specific user.
     */
    List<TeamMembership> findByUserOrderByJoinedAtDesc(User user);

    /**
     * Finds all memberships for a specific user by ID.
     */
    List<TeamMembership> findByUserIdOrderByJoinedAtDesc(Long userId);

    /**
     * Finds memberships by team and status.
     */
    List<TeamMembership> findByTeamAndStatus(Team team, TeamMembership.MembershipStatus status);

    /**
     * Finds memberships by team ID and status.
     */
    List<TeamMembership> findByTeamIdAndStatus(Long teamId, TeamMembership.MembershipStatus status);

    /**
     * Finds memberships by user and status.
     */
    List<TeamMembership> findByUserAndStatus(User user, TeamMembership.MembershipStatus status);

    /**
     * Finds memberships by user ID and status.
     */
    List<TeamMembership> findByUserIdAndStatus(Long userId, TeamMembership.MembershipStatus status);

    /**
     * Finds memberships by team and role.
     */
    List<TeamMembership> findByTeamAndRole(Team team, TeamMembership.MembershipRole role);

    /**
     * Finds memberships by team ID and role.
     */
    List<TeamMembership> findByTeamIdAndRole(Long teamId, TeamMembership.MembershipRole role);

    /**
     * Finds active memberships for a team.
     */
    List<TeamMembership> findByTeamAndStatusOrderByJoinedAtAsc(Team team, TeamMembership.MembershipStatus status);

    /**
     * Finds active memberships for a team by ID.
     */
    List<TeamMembership> findByTeamIdAndStatusOrderByJoinedAtAsc(Long teamId, TeamMembership.MembershipStatus status);

    /**
     * Finds active memberships for a user.
     */
    List<TeamMembership> findByUserAndStatusOrderByJoinedAtDesc(User user, TeamMembership.MembershipStatus status);

    /**
     * Finds active memberships for a user by ID.
     */
    List<TeamMembership> findByUserIdAndStatusOrderByJoinedAtDesc(Long userId, TeamMembership.MembershipStatus status);

    /**
     * Finds pending invitations for a team.
     */
    List<TeamMembership> findByTeamAndStatusOrderByJoinedAtDesc(Team team, TeamMembership.MembershipStatus status);

    /**
     * Finds team owners.
     */
    List<TeamMembership> findByTeamAndRoleAndStatus(Team team, TeamMembership.MembershipRole role, TeamMembership.MembershipStatus status);

    /**
     * Finds team owners by team ID.
     */
    List<TeamMembership> findByTeamIdAndRoleAndStatus(Long teamId, TeamMembership.MembershipRole role, TeamMembership.MembershipStatus status);

    /**
     * Finds team owner (single result).
     */
    @Query("SELECT tm FROM TeamMembership tm WHERE tm.team = :team AND tm.role = 'OWNER' AND tm.status = 'ACTIVE'")
    Optional<TeamMembership> findTeamOwner(@Param("team") Team team);

    /**
     * Finds team owner by team ID (single result).
     */
    @Query("SELECT tm FROM TeamMembership tm WHERE tm.team.id = :teamId AND tm.role = 'OWNER' AND tm.status = 'ACTIVE'")
    Optional<TeamMembership> findTeamOwnerByTeamId(@Param("teamId") Long teamId);

    /**
     * Finds team admins (owners and admins).
     */
    @Query("SELECT tm FROM TeamMembership tm WHERE tm.team = :team AND tm.role IN ('OWNER', 'ADMIN') AND tm.status = 'ACTIVE'")
    List<TeamMembership> findTeamAdmins(@Param("team") Team team);

    /**
     * Finds team admins by team ID.
     */
    @Query("SELECT tm FROM TeamMembership tm WHERE tm.team.id = :teamId AND tm.role IN ('OWNER', 'ADMIN') AND tm.status = 'ACTIVE'")
    List<TeamMembership> findTeamAdminsByTeamId(@Param("teamId") Long teamId);

    /**
     * Checks if user is a member of a team.
     */
    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END FROM TeamMembership tm WHERE tm.team = :team AND tm.user = :user AND tm.status = 'ACTIVE'")
    boolean isUserMemberOfTeam(@Param("team") Team team, @Param("user") User user);

    /**
     * Checks if user is a member of a team by IDs.
     */
    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END FROM TeamMembership tm WHERE tm.team.id = :teamId AND tm.user.id = :userId AND tm.status = 'ACTIVE'")
    boolean isUserMemberOfTeamById(@Param("teamId") Long teamId, @Param("userId") Long userId);

    /**
     * Checks if user is an admin of a team.
     */
    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END FROM TeamMembership tm WHERE tm.team = :team AND tm.user = :user AND tm.role IN ('OWNER', 'ADMIN') AND tm.status = 'ACTIVE'")
    boolean isUserAdminOfTeam(@Param("team") Team team, @Param("user") User user);

    /**
     * Checks if user is an admin of a team by IDs.
     */
    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END FROM TeamMembership tm WHERE tm.team.id = :teamId AND tm.user.id = :userId AND tm.role IN ('OWNER', 'ADMIN') AND tm.status = 'ACTIVE'")
    boolean isUserAdminOfTeamById(@Param("teamId") Long teamId, @Param("userId") Long userId);

    /**
     * Checks if user is the owner of a team.
     */
    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END FROM TeamMembership tm WHERE tm.team = :team AND tm.user = :user AND tm.role = 'OWNER' AND tm.status = 'ACTIVE'")
    boolean isUserOwnerOfTeam(@Param("team") Team team, @Param("user") User user);

    /**
     * Checks if user is the owner of a team by IDs.
     */
    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END FROM TeamMembership tm WHERE tm.team.id = :teamId AND tm.user.id = :userId AND tm.role = 'OWNER' AND tm.status = 'ACTIVE'")
    boolean isUserOwnerOfTeamById(@Param("teamId") Long teamId, @Param("userId") Long userId);

    /**
     * Counts active members of a team.
     */
    Long countByTeamAndStatus(Team team, TeamMembership.MembershipStatus status);

    /**
     * Counts active members of a team by ID.
     */
    Long countByTeamIdAndStatus(Long teamId, TeamMembership.MembershipStatus status);

    /**
     * Counts pending invitations for a team.
     */
    Long countByTeamAndStatusAndRole(Team team, TeamMembership.MembershipStatus status, TeamMembership.MembershipRole role);

    /**
     * Counts user's active memberships.
     */
    Long countByUserAndStatus(User user, TeamMembership.MembershipStatus status);

    /**
     * Counts user's active memberships by ID.
     */
    Long countByUserIdAndStatus(Long userId, TeamMembership.MembershipStatus status);

    /**
     * Finds expired invitations.
     */
    @Query("SELECT tm FROM TeamMembership tm WHERE tm.status = 'INVITED' AND tm.invitedAt < :expiryTime")
    List<TeamMembership> findExpiredInvitations(@Param("expiryTime") LocalDateTime expiryTime);

    /**
     * Updates invitation expiry status.
     */
    @Modifying
    @Query("UPDATE TeamMembership tm SET tm.status = 'INACTIVE', tm.updatedAt = CURRENT_TIMESTAMP WHERE tm.status = 'INVITED' AND tm.invitedAt < :expiryTime")
    int markExpiredInvitations(@Param("expiryTime") LocalDateTime expiryTime);

    /**
     * Finds recent membership activities.
     */
    @Query("SELECT tm FROM TeamMembership tm WHERE tm.updatedAt >= :since ORDER BY tm.updatedAt DESC")
    List<TeamMembership> findRecentActivities(@Param("since") LocalDateTime since);

    /**
     * Gets membership statistics for a team.
     */
    @Query("SELECT new map(" +
           "SUM(CASE WHEN tm.status = 'ACTIVE' THEN 1 ELSE 0 END) as activeMembers, " +
           "SUM(CASE WHEN tm.status = 'PENDING' THEN 1 ELSE 0 END) as pendingInvitations, " +
           "SUM(CASE WHEN tm.role = 'OWNER' THEN 1 ELSE 0 END) as owners, " +
           "SUM(CASE WHEN tm.role = 'ADMIN' THEN 1 ELSE 0 END) as admins, " +
           "SUM(CASE WHEN tm.role = 'MEMBER' THEN 1 ELSE 0 END) as members) " +
           "FROM TeamMembership tm WHERE tm.team = :team")
    Object getTeamMembershipStatistics(@Param("team") Team team);

    /**
     * Gets membership statistics for a team by ID.
     */
    @Query("SELECT new map(" +
           "SUM(CASE WHEN tm.status = 'ACTIVE' THEN 1 ELSE 0 END) as activeMembers, " +
           "SUM(CASE WHEN tm.status = 'PENDING' THEN 1 ELSE 0 END) as pendingInvitations, " +
           "SUM(CASE WHEN tm.role = 'OWNER' THEN 1 ELSE 0 END) as owners, " +
           "SUM(CASE WHEN tm.role = 'ADMIN' THEN 1 ELSE 0 END) as admins, " +
           "SUM(CASE WHEN tm.role = 'MEMBER' THEN 1 ELSE 0 END) as members) " +
           "FROM TeamMembership tm WHERE tm.team.id = :teamId")
    Object getTeamMembershipStatisticsByTeamId(@Param("teamId") Long teamId);

    /**
     * Deletes old inactive memberships.
     */
    @Modifying
    @Query("DELETE FROM TeamMembership tm WHERE tm.status = 'INACTIVE' AND tm.updatedAt < :cutoffDate")
    int deleteOldMemberships(@Param("cutoffDate") LocalDateTime cutoffDate);
}