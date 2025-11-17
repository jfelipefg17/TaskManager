package team22.project.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import team22.project.DTO.*;
import team22.project.Model.Team;
import team22.project.Model.TeamMembership;
import team22.project.Service.TeamService;
import team22.project.Service.TeamMembershipService;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for Team management operations.
 * Provides endpoints for team CRUD operations, member management, and team statistics.
 */
@RestController
@RequestMapping("/api/teams")
@Validated
@CrossOrigin(origins = "*")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @Autowired
    private TeamMembershipService teamMembershipService;

    /**
     * Creates a new team.
     */
    @PostMapping
    public ResponseEntity<TeamDTO> createTeam(
            @Valid @RequestBody CreateTeamRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userId = userDetails.getUsername(); // Assuming username is the user ID
            
            Team team = teamService.createTeam(
                request.getName(),
                request.getDisplayName(),
                request.getDescription(),
                Team.Visibility.valueOf(request.getVisibility().toUpperCase()),
                request.getMaxMembers(),
                userId
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(new TeamDTO(team));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets all teams (public teams only for non-authenticated users).
     */
    @GetMapping
    public ResponseEntity<List<TeamDTO>> getAllTeams() {
        try {
            List<Team> teams = teamService.getPublicTeams();
            List<TeamDTO> teamDTOs = teams.stream()
                .map(TeamDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(teamDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets a specific team by ID.
     */
    @GetMapping("/{teamId}")
    public ResponseEntity<TeamDTO> getTeam(@PathVariable Long teamId) {
        try {
            Team team = teamService.getTeamById(teamId);
            return ResponseEntity.ok(new TeamDTO(team));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates a team.
     */
    @PutMapping("/{teamId}")
    public ResponseEntity<TeamDTO> updateTeam(
            @PathVariable Long teamId,
            @Valid @RequestBody UpdateTeamRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userId = userDetails.getUsername();
            
            Team team = teamService.updateTeam(
                teamId,
                request.getDisplayName(),
                request.getDescription(),
                Team.Visibility.valueOf(request.getVisibility().toUpperCase()),
                request.getMaxMembers(),
                userId
            );
            
            return ResponseEntity.ok(new TeamDTO(team));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Archives a team.
     */
    @PostMapping("/{teamId}/archive")
    public ResponseEntity<Void> archiveTeam(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userId = userDetails.getUsername();
            teamService.archiveTeam(teamId, userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Deletes a team permanently.
     */
    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> deleteTeam(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String userId = userDetails.getUsername();
            teamService.deleteTeam(teamId, userId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets teams for the current user.
     */
    @GetMapping("/my-teams")
    public ResponseEntity<List<TeamDTO>> getMyTeams(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            List<Team> teams = teamService.getUserTeams(userId);
            List<TeamDTO> teamDTOs = teams.stream()
                .map(TeamDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(teamDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Searches teams by name or display name.
     */
    @GetMapping("/search")
    public ResponseEntity<List<TeamDTO>> searchTeams(@RequestParam String query) {
        try {
            List<Team> teams = teamService.searchTeams(query);
            List<TeamDTO> teamDTOs = teams.stream()
                .map(TeamDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(teamDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Invites a user to join the team.
     */
    @PostMapping("/{teamId}/invite")
    public ResponseEntity<TeamMembershipDTO> inviteMember(
            @PathVariable Long teamId,
            @Valid @RequestBody InviteMemberRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long inviterId = Long.parseLong(userDetails.getUsername());
            
            TeamMembership membership = teamService.inviteUserToTeam(
                teamId,
                request.getUserId(),
                TeamMembership.MembershipRole.valueOf(request.getRole().toUpperCase()),
                inviterId
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(new TeamMembershipDTO(membership));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Removes a member from the team.
     */
    @DeleteMapping("/{teamId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long removerId = Long.parseLong(userDetails.getUsername());
            teamService.removeMemberFromTeam(teamId, userId, removerId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates a member's role.
     */
    @PutMapping("/{teamId}/members/{userId}/role")
    public ResponseEntity<TeamMembershipDTO> updateMemberRole(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            @Valid @RequestBody UpdateMemberRoleRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long updaterId = Long.parseLong(userDetails.getUsername());
            
            TeamMembership membership = teamService.updateMemberRole(
                teamId,
                userId,
                TeamMembership.MembershipRole.valueOf(request.getRole().toUpperCase()),
                updaterId
            );
            
            return ResponseEntity.ok(new TeamMembershipDTO(membership));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets all members of a team.
     */
    @GetMapping("/{teamId}/members")
    public ResponseEntity<List<TeamMembershipDTO>> getTeamMembers(@PathVariable Long teamId) {
        try {
            List<TeamMembership> memberships = teamMembershipService.getActiveTeamMemberships(teamId);
            List<TeamMembershipDTO> membershipDTOs = memberships.stream()
                .map(TeamMembershipDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(membershipDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets pending invitations for a team.
     */
    @GetMapping("/{teamId}/invitations")
    public ResponseEntity<List<TeamMembershipDTO>> getPendingInvitations(@PathVariable Long teamId) {
        try {
            List<TeamMembership> invitations = teamMembershipService.getPendingInvitations(teamId);
            List<TeamMembershipDTO> invitationDTOs = invitations.stream()
                .map(TeamMembershipDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(invitationDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Checks if a team name is available.
     */
    @GetMapping("/check-name")
    public ResponseEntity<Boolean> checkTeamNameAvailability(@RequestParam String name) {
        try {
            boolean available = teamService.isTeamNameAvailable(name);
            return ResponseEntity.ok(available);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets team statistics.
     */
    @GetMapping("/statistics")
    public ResponseEntity<Object> getTeamStatistics() {
        try {
            Object statistics = teamService.getTeamStatistics();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}