package team22.project.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team22.project.Model.Team;
import team22.project.Model.TeamMembership;
import team22.project.Repository.TeamRepository;
import team22.project.Repository.TeamMembershipRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for TeamMembership management operations.
 * Provides business logic for membership invitations, acceptance, role management, and permissions.
 */
@Service
@Transactional
public class TeamMembershipService {

    @Autowired
    private TeamMembershipRepository teamMembershipRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamService teamService;

    /**
     * Accepts an invitation to join a team.
     */
    public TeamMembership acceptInvitation(Long membershipId, Long userId) {
        TeamMembership membership = teamMembershipRepository.findById(membershipId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found: " + membershipId));

        // Verify the invitation belongs to the user
        if (!membership.getUser().getId().equals(userId)) {
            throw new SecurityException("Invitation does not belong to this user");
        }

        // Check if invitation is still valid
        if (membership.getStatus() != TeamMembership.MembershipStatus.INVITED) {
            throw new IllegalStateException("Invitation is no longer valid");
        }

        // Check team capacity
        Team team = membership.getTeam();
        if (team.getMaxMembers() != null && team.getMaxMembers() > 0 && 
            team.getMemberCount() >= team.getMaxMembers()) {
            throw new IllegalStateException("Team has reached maximum capacity");
        }

        // Accept the invitation
        membership.setStatus(TeamMembership.MembershipStatus.ACTIVE);
        membership.setAcceptedAt(LocalDateTime.now());
        membership.setJoinedAt(LocalDateTime.now());
        membership.setUpdatedAt(LocalDateTime.now());
        membership.setPermissionsBasedOnRole();

        TeamMembership savedMembership = teamMembershipRepository.save(membership);

        // Update team member count
        teamService.updateTeamMemberCount(team.getId());

        return savedMembership;
    }

    /**
     * Rejects an invitation to join a team.
     */
    public void rejectInvitation(Long membershipId, Long userId) {
        TeamMembership membership = teamMembershipRepository.findById(membershipId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found: " + membershipId));

        // Verify the invitation belongs to the user
        if (!membership.getUser().getId().equals(userId)) {
            throw new SecurityException("Invitation does not belong to this user");
        }

        // Check if invitation is still valid
        if (membership.getStatus() != TeamMembership.MembershipStatus.INVITED) {
            throw new IllegalStateException("Invitation is no longer valid");
        }

        // Reject the invitation
        membership.setStatus(TeamMembership.MembershipStatus.INACTIVE);
        membership.setUpdatedAt(LocalDateTime.now());
        teamMembershipRepository.save(membership);
    }

    /**
     * Leaves a team.
     */
    public void leaveTeam(Long teamId, Long userId) {
        TeamMembership membership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        // Check if user is active member
        if (membership.getStatus() != TeamMembership.MembershipStatus.ACTIVE) {
            throw new IllegalStateException("User is not an active member of this team");
        }

        // Check if this is the last owner
        if (membership.getRole() == TeamMembership.MembershipRole.OWNER) {
            long ownerCount = teamMembershipRepository.countByTeamAndStatusAndRole(
                membership.getTeam(), TeamMembership.MembershipStatus.ACTIVE, TeamMembership.MembershipRole.OWNER);
            
            if (ownerCount <= 1) {
                throw new IllegalStateException("Cannot leave team as the last owner. Transfer ownership first.");
            }
        }

        // Leave the team
        membership.setStatus(TeamMembership.MembershipStatus.INACTIVE);
        membership.setUpdatedAt(LocalDateTime.now());
        teamMembershipRepository.save(membership);

        // Update team member count
        teamService.updateTeamMemberCount(teamId);
    }

    /**
     * Transfers team ownership to another member.
     */
    public void transferOwnership(Long teamId, Long currentOwnerId, Long newOwnerId) {
        // Find current owner membership
        TeamMembership currentOwnerMembership = teamMembershipRepository.findByTeamIdAndUserId(teamId, currentOwnerId)
            .orElseThrow(() -> new IllegalArgumentException("Current owner membership not found"));

        // Find new owner membership
        TeamMembership newOwnerMembership = teamMembershipRepository.findByTeamIdAndUserId(teamId, newOwnerId)
            .orElseThrow(() -> new IllegalArgumentException("New owner membership not found"));

        // Verify current user is owner
        if (currentOwnerMembership.getRole() != TeamMembership.MembershipRole.OWNER ||
            currentOwnerMembership.getStatus() != TeamMembership.MembershipStatus.ACTIVE) {
            throw new SecurityException("User is not the current owner of this team");
        }

        // Verify new owner is active member
        if (newOwnerMembership.getStatus() != TeamMembership.MembershipStatus.ACTIVE) {
            throw new IllegalStateException("New owner must be an active member of the team");
        }

        // Transfer ownership
        currentOwnerMembership.setRole(TeamMembership.MembershipRole.ADMIN);
        currentOwnerMembership.setUpdatedAt(LocalDateTime.now());
        currentOwnerMembership.setPermissionsBasedOnRole();

        newOwnerMembership.setRole(TeamMembership.MembershipRole.OWNER);
        newOwnerMembership.setUpdatedAt(LocalDateTime.now());
        newOwnerMembership.setPermissionsBasedOnRole();

        teamMembershipRepository.save(currentOwnerMembership);
        teamMembershipRepository.save(newOwnerMembership);
    }

    /**
     * Updates member permissions.
     */
    public TeamMembership updateMemberPermissions(Long membershipId, Long updatedByUserId,
                                                 boolean canInvite, boolean canManageTeam,
                                                 boolean canCreateTasks, boolean canAssignTasks,
                                                 boolean canViewAllTasks) {
        
        TeamMembership membership = teamMembershipRepository.findById(membershipId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found: " + membershipId));

        // Check if updater has permission
        if (!teamService.isUserAdminOfTeam(membership.getTeam().getId(), updatedByUserId)) {
            throw new SecurityException("User does not have permission to update member permissions");
        }

        // Update permissions
        membership.setCanInvite(canInvite);
        membership.setCanManageTeam(canManageTeam);
        membership.setCanCreateTasks(canCreateTasks);
        membership.setCanAssignTasks(canAssignTasks);
        membership.setCanViewAllTasks(canViewAllTasks);
        membership.setUpdatedAt(LocalDateTime.now());

        return teamMembershipRepository.save(membership);
    }

    /**
     * Gets membership by ID.
     */
    @Transactional(readOnly = true)
    public TeamMembership getMembershipById(Long membershipId) {
        return teamMembershipRepository.findById(membershipId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found: " + membershipId));
    }

    /**
     * Gets membership by team and user.
     */
    @Transactional(readOnly = true)
    public Optional<TeamMembership> getMembershipByTeamAndUser(Long teamId, Long userId) {
        return teamMembershipRepository.findByTeamIdAndUserId(teamId, userId);
    }

    /**
     * Gets all memberships for a team.
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getTeamMemberships(Long teamId) {
        return teamMembershipRepository.findByTeamIdOrderByJoinedAtAsc(teamId);
    }

    /**
     * Gets active memberships for a team.
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getActiveTeamMemberships(Long teamId) {
        return teamMembershipRepository.findByTeamIdAndStatusOrderByJoinedAtAsc(teamId, TeamMembership.MembershipStatus.ACTIVE);
    }

    /**
     * Gets pending invitations for a team.
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getPendingInvitations(Long teamId) {
        return teamMembershipRepository.findByTeamIdAndStatus(teamId, TeamMembership.MembershipStatus.INVITED);
    }

    /**
     * Gets all memberships for a user.
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getUserMemberships(Long userId) {
        return teamMembershipRepository.findByUserIdOrderByJoinedAtDesc(userId);
    }

    /**
     * Gets active memberships for a user.
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getUserActiveMemberships(Long userId) {
        return teamMembershipRepository.findByUserIdAndStatusOrderByJoinedAtDesc(userId, TeamMembership.MembershipStatus.ACTIVE);
    }

    /**
     * Gets pending invitations for a user.
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getUserPendingInvitations(Long userId) {
        return teamMembershipRepository.findByUserIdAndStatus(userId, TeamMembership.MembershipStatus.INVITED);
    }

    /**
     * Gets team admins (owners and admins).
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getTeamAdmins(Long teamId) {
        return teamMembershipRepository.findTeamAdminsByTeamId(teamId);
    }

    /**
     * Gets team owner.
     */
    @Transactional(readOnly = true)
    public Optional<TeamMembership> getTeamOwner(Long teamId) {
        return teamMembershipRepository.findTeamOwnerByTeamId(teamId);
    }

    /**
     * Checks if a user has specific permission in a team.
     */
    @Transactional(readOnly = true)
    public boolean hasPermission(Long teamId, Long userId, String permission) {
        Optional<TeamMembership> membership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId);
        
        if (membership.isEmpty() || membership.get().getStatus() != TeamMembership.MembershipStatus.ACTIVE) {
            return false;
        }

        TeamMembership m = membership.get();
        
        return switch (permission.toLowerCase()) {
            case "invite" -> m.isCanInvite();
            case "manage_team" -> m.isCanManageTeam();
            case "create_tasks" -> m.isCanCreateTasks();
            case "assign_tasks" -> m.isCanAssignTasks();
            case "view_all_tasks" -> m.isCanViewAllTasks();
            default -> false;
        };
    }

    /**
     * Gets membership statistics for a team.
     */
    @Transactional(readOnly = true)
    public Object getTeamMembershipStatistics(Long teamId) {
        Team team = teamRepository.findById(teamId)
            .orElseThrow(() -> new IllegalArgumentException("Team not found: " + teamId));
        return teamMembershipRepository.getTeamMembershipStatistics(team);
    }

    /**
     * Finds recent membership activities.
     */
    @Transactional(readOnly = true)
    public List<TeamMembership> getRecentActivities(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return teamMembershipRepository.findRecentActivities(since);
    }

    /**
     * Cleans up old inactive memberships.
     */
    public int cleanupOldMemberships(int daysCutoff) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysCutoff);
        return teamMembershipRepository.deleteOldMemberships(cutoffDate);
    }

    /**
     * Generates an invitation token.
     */
    public String generateInvitationToken() {
        return UUID.randomUUID().toString();
    }

    /**
     * Suspends a team member.
     */
    public TeamMembership suspendMember(Long teamId, Long userId, Long suspendedByUserId, String reason) {
        TeamMembership membership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        // Check permissions
        if (!teamService.isUserAdminOfTeam(teamId, suspendedByUserId)) {
            throw new SecurityException("User does not have permission to suspend members");
        }

        // Cannot suspend owners
        if (membership.getRole() == TeamMembership.MembershipRole.OWNER) {
            throw new IllegalStateException("Cannot suspend team owner");
        }

        // Suspend the member
        membership.setStatus(TeamMembership.MembershipStatus.SUSPENDED);
        membership.setNotes(reason);
        membership.setUpdatedAt(LocalDateTime.now());

        return teamMembershipRepository.save(membership);
    }

    /**
     * Reactivates a suspended team member.
     */
    public TeamMembership reactivateMember(Long teamId, Long userId, Long reactivatedByUserId) {
        TeamMembership membership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        // Check permissions
        if (!teamService.isUserAdminOfTeam(teamId, reactivatedByUserId)) {
            throw new SecurityException("User does not have permission to reactivate members");
        }

        // Check if member is suspended
        if (membership.getStatus() != TeamMembership.MembershipStatus.SUSPENDED) {
            throw new IllegalStateException("Member is not currently suspended");
        }

        // Reactivate the member
        membership.setStatus(TeamMembership.MembershipStatus.ACTIVE);
        membership.setNotes(null);
        membership.setUpdatedAt(LocalDateTime.now());

        return teamMembershipRepository.save(membership);
    }

    /**
     * Removes a team member from the team.
     */
    public void removeMember(Long teamId, Long userId, Long removedByUserId) {
        TeamMembership membership = teamMembershipRepository.findByTeamIdAndUserId(teamId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        // Check permissions - only admins and owners can remove members
        if (!teamService.isUserAdminOfTeam(teamId, removedByUserId)) {
            throw new SecurityException("User does not have permission to remove members");
        }

        // Cannot remove the owner
        if (membership.getRole() == TeamMembership.MembershipRole.OWNER) {
            throw new IllegalStateException("Cannot remove team owner. Transfer ownership first.");
        }

        // Cannot remove yourself unless you're leaving (use leaveTeam for that)
        if (userId.equals(removedByUserId)) {
            throw new IllegalStateException("Use leaveTeam method to leave a team");
        }

        // Only owners can remove admins
        TeamMembership removerMembership = teamMembershipRepository.findByTeamIdAndUserId(teamId, removedByUserId)
            .orElseThrow(() -> new SecurityException("Remover is not a member of this team"));
        
        if (membership.getRole() == TeamMembership.MembershipRole.ADMIN && 
            removerMembership.getRole() != TeamMembership.MembershipRole.OWNER) {
            throw new SecurityException("Only team owners can remove admins");
        }

        // Remove the membership
        teamMembershipRepository.delete(membership);
    }

    /**
     * Gets all members of a team.
     */
    public List<TeamMembership> getTeamMembers(Long teamId) {
        if (!teamRepository.existsById(teamId)) {
            throw new IllegalArgumentException("Team not found: " + teamId);
        }
        
        return teamMembershipRepository.findByTeamIdOrderByJoinedAtAsc(teamId);
    }
}