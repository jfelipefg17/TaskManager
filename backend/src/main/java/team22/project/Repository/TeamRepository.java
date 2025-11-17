package team22.project.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team22.project.Model.Team;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Team entity.
 * Provides CRUD operations and custom queries for team management.
 */
@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    /**
     * Finds a team by its unique name.
     */
    Optional<Team> findByName(String name);

    /**
     * Finds teams by visibility.
     */
    List<Team> findByVisibility(Team.Visibility visibility);

    /**
     * Finds teams by status.
     */
    List<Team> findByStatus(Team.Status status);

    /**
     * Finds active teams only.
     */
    List<Team> findByStatusOrderByCreatedAtDesc(Team.Status status);

    /**
     * Finds teams created by a specific user.
     */
    List<Team> findByCreatedByUserIdOrderByCreatedAtDesc(String createdByUserId);

    /**
     * Finds public teams ordered by member count (most popular first).
     */
    @Query("SELECT t FROM Team t WHERE t.visibility = 'PUBLIC' AND t.status = 'ACTIVE' ORDER BY t.memberCount DESC, t.createdAt DESC")
    List<Team> findPublicTeamsOrderByPopularity();

    /**
     * Finds teams that a user is a member of.
     */
    @Query("SELECT t FROM Team t JOIN t.memberships m WHERE m.user.id = :userId AND m.status = 'ACTIVE'")
    List<Team> findTeamsByUserId(@Param("userId") Long userId);

    /**
     * Finds teams that a user owns.
     */
    @Query("SELECT t FROM Team t JOIN t.memberships m WHERE m.user.id = :userId AND m.status = 'ACTIVE' AND m.role = 'OWNER'")
    List<Team> findTeamsOwnedByUserId(@Param("userId") Long userId);

    /**
     * Finds teams that a user can admin (owner or admin role).
     */
    @Query("SELECT t FROM Team t JOIN t.memberships m WHERE m.user.id = :userId AND m.status = 'ACTIVE' AND m.role IN ('OWNER', 'ADMIN')")
    List<Team> findTeamsAdminByUserId(@Param("userId") Long userId);

    /**
     * Finds teams by name containing the search term (case-insensitive).
     */
    @Query("SELECT t FROM Team t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(t.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Team> findByNameOrDisplayNameContainingIgnoreCase(@Param("searchTerm") String searchTerm);

    /**
     * Finds teams by description containing the search term.
     */
    List<Team> findByDescriptionContainingIgnoreCase(String searchTerm);

    /**
     * Finds teams with member count greater than or equal to specified value.
     */
    List<Team> findByMemberCountGreaterThanEqual(Integer minMembers);

    /**
     * Finds teams with member count less than or equal to specified value.
     */
    List<Team> findByMemberCountLessThanEqual(Integer maxMembers);

    /**
     * Counts total number of teams.
     */
    @Query("SELECT COUNT(t) FROM Team t")
    Long countAllTeams();

    /**
     * Counts teams by status.
     */
    Long countByStatus(Team.Status status);

    /**
     * Counts teams by visibility.
     */
    Long countByVisibility(Team.Visibility visibility);

    /**
     * Finds teams that are not at maximum capacity.
     */
    @Query("SELECT t FROM Team t WHERE t.maxMembers = 0 OR t.maxMembers IS NULL OR t.memberCount < t.maxMembers")
    List<Team> findTeamsWithAvailableSpace();

    /**
     * Checks if a team name is available (case-insensitive).
     */
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN false ELSE true END FROM Team t WHERE LOWER(t.name) = LOWER(:name)")
    boolean isTeamNameAvailable(@Param("name") String name);

    /**
     * Finds teams created in the last N days.
     */
    @Query("SELECT t FROM Team t WHERE t.createdAt >= CURRENT_TIMESTAMP - :days DAY")
    List<Team> findTeamsCreatedInLastDays(@Param("days") int days);

    /**
     * Finds the most active teams based on task completion.
     */
    @Query("SELECT t FROM Team t WHERE t.status = 'ACTIVE' ORDER BY t.completedTasks DESC, t.totalTasks DESC")
    List<Team> findMostActiveTeams();

    /**
     * Gets team statistics summary.
     */
    @Query("SELECT new map(COUNT(t) as totalTeams, " +
           "SUM(CASE WHEN t.status = 'ACTIVE' THEN 1 ELSE 0 END) as activeTeams, " +
           "SUM(t.memberCount) as totalMembers, " +
           "AVG(t.memberCount) as avgMembersPerTeam) " +
           "FROM Team t")
    List<Object> getTeamStatistics();
}