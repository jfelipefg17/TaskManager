package team22.project.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team22.project.Model.Team;
import team22.project.Model.TeamMembership;
import team22.project.Model.User;
import team22.project.Repository.TeamRepository;
import team22.project.Repository.TeamMembershipRepository;
import team22.project.Repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Team management operations.
 * Provides business logic for team CRUD operations, member management, and team statistics.
 */
@Service
@Transactional
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMembershipRepository teamMembershipRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Creates a new team with the specified creator as owner.
     */
    public Team createTeam(String name, String displayName, String description, 
                          Team.Visibility visibility, Integer maxMembers, String createdByUserId) {
        
        // Check if team name is available
        if (!isTeamNameAvailable(name)) {
            throw new IllegalArgumentException("Team name '" + name + "' is already taken");
        }

        // Find the creator user
        User creator = userRepository.findById(Long.parseLong(createdByUserId))
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + createdByUserId));

        // Create the team
        Team team = new Team();
        team.setName(name);
        team.setDisplayName(displayName);
        team.setDescription(description);
        team.setVisibility(visibility);
        team.setMaxMembers(maxMembers);
        team.setCreatedByUserId(createdByUserId);
        team.setStatus(Team.Status.ACTIVE);
        team.setCreatedAt(LocalDateTime.now());
        team.setUpdatedAt(LocalDateTime.now());

        Team savedTeam = teamRepository.save(team);

        // Add creator as owner
        addMemberToTeam(savedTeam, creator, TeamMembership.MembershipRole.OWNER);

        return savedTeam;
    }

    /**
     * Updates an existing team.
     */
    public Team updateTeam(Long teamId, String displayName, String description, 
                          Team.Visibility visibility, Integer maxMembers, String updatedByUserId) {
        
        Team team = getTeamById(teamId);
        
        // Check if user has permission to update
        if (!canUserManageTeam(teamId, Long.parseLong(updatedByUserId))) {
            throw new SecurityException("User does not have permission to update this team");
        }

        team.setDisplayName(displayName);
        team.setDescription(description);
        team.setVisibility(visibility);
        team.setMaxMembers(maxMembers);
        team.setUpdatedAt(LocalDateTime.now());

        return teamRepository.save(team);
    }

    /**
     * Archives a team (soft delete).
     */
    public void archiveTeam(Long teamId, String archivedByUserId) {
        Team team = getTeamById(teamId);
        
        // Check if user has permission to archive
        if (!isUserOwnerOfTeam(teamId, Long.parseLong(archivedByUserId))) {
            throw new SecurityException("Only team owner can archive the team");
        }

        team.setStatus(Team.Status.ARCHIVED);
        team.setUpdatedAt(LocalDateTime.now());
        teamRepository.save(team);
    }

    /**
     * Permanently deletes a team and all associated data.
     */
    public void deleteTeam(Long teamId, String deletedByUserId) {
        Team team = getTeamById(teamId);
        
        // Check if user has permission to delete
        if (!isUserOwnerOfTeam(teamId, Long.parseLong(deletedByUserId))) {
            throw new SecurityException("Only team owner can delete the team");
        }

        // Delete all memberships first
        List<TeamMembership> memberships = teamMembershipRepository.findByTeamIdOrderByJoinedAtAsc(teamId);
        teamMembershipRepository.deleteAll(memberships);

        // Delete the team
        teamRepository.delete(team);
    }

    /**
     * Gets a team by ID.
     */
    @Transactional(readOnly = true)
    public Team getTeamById(Long teamId) {
        return teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException("Team not found: " + teamId));
    }

    /**
     * Gets a team by name.
     */
    @Transactional(readOnly = true)
    public Optional<Team> getTeamByName(String name) {
        return teamRepository.findByName(name);
    }

    /**
     * Gets all teams.
     */
    @Transactional(readOnly = true)
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    /**
     * Gets active teams.
     */
    @Transactional(readOnly = true)
    public List<Team> getActiveTeams() {
        return teamRepository.findByStatusOrderByCreatedAtDesc(Team.Status.ACTIVE);
    }

    /**
     * Gets public teams ordered by popularity.
     */
    @Transactional(readOnly = true)
    public List<Team> getPublicTeams() {
        return teamRepository.findPublicTeamsOrderByPopularity();
    }

    /**
     * Gets teams that a user is a member of.
     */
    @Transactional(readOnly = true)
    public List<Team> getUserTeams(Long userId) {
        return teamRepository.findTeamsByUserId(userId);
    }

    /**
     * Gets teams that a user owns.
     */
    @Transactional(readOnly = true)
    public List<Team> getUserOwnedTeams(Long userId) {
        return teamRepository.findTeamsOwnedByUserId(userId);
    }

    /**
     * Gets teams that a user can admin.
     */
    @Transactional(readOnly = true)
    public List<Team> getUserAdminTeams(Long userId) {
        return teamRepository.findTeamsAdminByUserId(userId);
    }

    /**
     * Searches teams by name or display name.
     */
    @Transactional(readOnly = true)
    public List<Team> searchTeams(String searchTerm) {
        return teamRepository.findByNameOrDisplayNameContainingIgnoreCase(searchTerm);
    }

    /**
     * Gets teams with available space.
     */
    @Transactional(readOnly = true)
    public List<Team> getTeamsWithAvailableSpace() {
        return teamRepository.findTeamsWithAvailableSpace();
    }

    /**
     * Checks if a team name is available.
     */
    @Transactional(readOnly = true)
    public boolean isTeamNameAvailable(String name) {
        return teamRepository.isTeamNameAvailable(name);
    }

    /**
     * Adds a member to a team directly.
     */
    public TeamMembership addMemberToTeam(Team team, User user, TeamMembership.MembershipRole role) {
        // Check if user is already a member
        if (isUserMemberOfTeam(team.getId(), user.getId())) {
            throw new IllegalStateException("User is already a member of this team");
        }

        // Check team capacity
        if (team.getMaxMembers() != null && team.getMaxMembers() > 0 && 
            team.getMemberCount() >= team.getMaxMembers()) {
            throw new IllegalStateException("Team has reached maximum capacity");
        }

        // Create membership
        TeamMembership membership = new TeamMembership();
        membership.setTeam(team);
        membership.setUser(user);
        membership.setRole(role);
        membership.setStatus(TeamMembership.MembershipStatus.ACTIVE);
        membership.setJoinedAt(LocalDateTime.now());
        membership.setUpdatedAt(LocalDateTime.now());

        TeamMembership savedMembership = teamMembershipRepository.save(membership);

        // Update team member count
        updateTeamMemberCount(team.getId());

        return savedMembership;
    }

    /**
     * Invites a user to join a team.
     */
    public TeamMembership inviteUserToTeam(Long teamId, Long userId, 
                                          TeamMembership.MembershipRole role, Long invitedByUserId) {
        
        Team team = getTeamById(teamId);
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Check if inviter has permission
        if (!canUserManageTeam(teamId, invitedByUserId)) {
            throw new SecurityException("User does not have permission to invite members");
        }

        // Check if user is already a member or has pending invitation
        Optional<TeamMembership> existingMembership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId);
        if (existingMembership.isPresent()) {
            TeamMembership.MembershipStatus status = existingMembership.get().getStatus();
            if (status == TeamMembership.MembershipStatus.ACTIVE) {
                throw new IllegalStateException("User is already a member of this team");
            } else if (status == TeamMembership.MembershipStatus.INVITED) {
                throw new IllegalStateException("User already has a pending invitation");
            }
        }

        // Check team capacity
        if (team.getMaxMembers() != null && team.getMaxMembers() > 0 && 
            team.getMemberCount() >= team.getMaxMembers()) {
            throw new IllegalStateException("Team has reached maximum capacity");
        }

        // Create invitation
        TeamMembership invitation = new TeamMembership();
        invitation.setTeam(team);
        invitation.setUser(user);
        invitation.setRole(role);
        invitation.setStatus(TeamMembership.MembershipStatus.INVITED);
        invitation.setInvitedAt(LocalDateTime.now());
        invitation.setInvitedByUserId(invitedByUserId.toString());
        invitation.setUpdatedAt(LocalDateTime.now());

        return teamMembershipRepository.save(invitation);
    }

    /**
     * Removes a member from a team.
     */
    public void removeMemberFromTeam(Long teamId, Long userId, Long removedByUserId) {
        TeamMembership membership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        // Check permissions
        if (!canUserRemoveMember(teamId, userId, removedByUserId)) {
            throw new SecurityException("User does not have permission to remove this member");
        }

        // Cannot remove the last owner
        if (membership.getRole() == TeamMembership.MembershipRole.OWNER) {
            long ownerCount = teamMembershipRepository.countByTeamIdAndStatus(teamId, TeamMembership.MembershipStatus.ACTIVE);
            if (ownerCount <= 1) {
                throw new IllegalStateException("Cannot remove the last owner of the team");
            }
        }

        membership.setStatus(TeamMembership.MembershipStatus.INACTIVE);
        membership.setUpdatedAt(LocalDateTime.now());
        teamMembershipRepository.save(membership);

        // Update team member count
        updateTeamMemberCount(teamId);
    }

    /**
     * Changes a member's role in a team.
     */
    public TeamMembership updateMemberRole(Long teamId, Long userId, 
                                         TeamMembership.MembershipRole newRole, Long updatedByUserId) {
        
        TeamMembership membership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        // Check permissions
        if (!canUserManageTeam(teamId, updatedByUserId)) {
            throw new SecurityException("User does not have permission to change member roles");
        }

        // Cannot demote the last owner
        if (membership.getRole() == TeamMembership.MembershipRole.OWNER && 
            newRole != TeamMembership.MembershipRole.OWNER) {
            
            long ownerCount = teamMembershipRepository.countByTeamAndStatusAndRole(
                membership.getTeam(), TeamMembership.MembershipStatus.ACTIVE, TeamMembership.MembershipRole.OWNER);
            
            if (ownerCount <= 1) {
                throw new IllegalStateException("Cannot demote the last owner of the team");
            }
        }

        membership.setRole(newRole);
        membership.setUpdatedAt(LocalDateTime.now());
        
        return teamMembershipRepository.save(membership);
    }

    /**
     * Checks if a user is a member of a team.
     */
    @Transactional(readOnly = true)
    public boolean isUserMemberOfTeam(Long teamId, Long userId) {
        return teamMembershipRepository.isUserMemberOfTeamById(teamId, userId);
    }

    /**
     * Checks if a user is an admin of a team.
     */
    @Transactional(readOnly = true)
    public boolean isUserAdminOfTeam(Long teamId, Long userId) {
        return teamMembershipRepository.isUserAdminOfTeamById(teamId, userId);
    }

    /**
     * Checks if a user is the owner of a team.
     */
    @Transactional(readOnly = true)
    public boolean isUserOwnerOfTeam(Long teamId, Long userId) {
        return teamMembershipRepository.isUserOwnerOfTeamById(teamId, userId);
    }

    /**
     * Checks if a user can manage a team (owner or admin).
     */
    @Transactional(readOnly = true)
    public boolean canUserManageTeam(Long teamId, Long userId) {
        return isUserAdminOfTeam(teamId, userId);
    }

    /**
     * Checks if a user can remove a specific member.
     */
    @Transactional(readOnly = true)
    public boolean canUserRemoveMember(Long teamId, Long memberUserId, Long requestingUserId) {
        // Users can remove themselves
        if (memberUserId.equals(requestingUserId)) {
            return true;
        }
        
        // Admins can remove non-admin members
        if (isUserAdminOfTeam(teamId, requestingUserId)) {
            return !isUserAdminOfTeam(teamId, memberUserId) || isUserOwnerOfTeam(teamId, requestingUserId);
        }
        
        return false;
    }

    /**
     * Updates the member count for a team.
     */
    public void updateTeamMemberCount(Long teamId) {
        Long memberCount = teamMembershipRepository.countByTeamIdAndStatus(teamId, TeamMembership.MembershipStatus.ACTIVE);
        Team team = getTeamById(teamId);
        team.setMemberCount(memberCount.intValue());
        team.setUpdatedAt(LocalDateTime.now());
        teamRepository.save(team);
    }

    /**
     * Gets team statistics.
     */
    @Transactional(readOnly = true)
    public Object getTeamStatistics() {
        return teamRepository.getTeamStatistics();
    }

    /**
     * Gets the most active teams.
     */
    @Transactional(readOnly = true)
    public List<Team> getMostActiveTeams() {
        return teamRepository.findMostActiveTeams();
    }

    /**
     * Cleans up expired invitations.
     */
    public int cleanupExpiredInvitations(int expiryDays) {
        LocalDateTime expiryTime = LocalDateTime.now().minusDays(expiryDays);
        return teamMembershipRepository.markExpiredInvitations(expiryTime);
    }
}