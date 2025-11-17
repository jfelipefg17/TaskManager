package team22.project.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import team22.project.DTO.TeamMembershipDTO;
import team22.project.Model.TeamMembership;
import team22.project.Service.TeamMembershipService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for TeamMembership management operations.
 * Provides endpoints for invitation management, role updates, and permission handling.
 */
@RestController
@RequestMapping("/api/memberships")
@CrossOrigin(origins = "*")
public class TeamMembershipController {

    @Autowired
    private TeamMembershipService teamMembershipService;

    /**
     * Accepts an invitation to join a team.
     */
    @PostMapping("/{membershipId}/accept")
    public ResponseEntity<TeamMembershipDTO> acceptInvitation(
            @PathVariable Long membershipId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            TeamMembership membership = teamMembershipService.acceptInvitation(membershipId, userId);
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
     * Rejects an invitation to join a team.
     */
    @PostMapping("/{membershipId}/reject")
    public ResponseEntity<Void> rejectInvitation(
            @PathVariable Long membershipId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            teamMembershipService.rejectInvitation(membershipId, userId);
            return ResponseEntity.ok().build();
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
     * Leaves a team.
     */
    @PostMapping("/teams/{teamId}/leave")
    public ResponseEntity<Void> leaveTeam(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            teamMembershipService.leaveTeam(teamId, userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Transfers team ownership to another member.
     */
    @PostMapping("/teams/{teamId}/transfer-ownership/{newOwnerId}")
    public ResponseEntity<Void> transferOwnership(
            @PathVariable Long teamId,
            @PathVariable Long newOwnerId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long currentOwnerId = Long.parseLong(userDetails.getUsername());
            teamMembershipService.transferOwnership(teamId, currentOwnerId, newOwnerId);
            return ResponseEntity.ok().build();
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
     * Gets all memberships for the current user.
     */
    @GetMapping("/my-memberships")
    public ResponseEntity<List<TeamMembershipDTO>> getMyMemberships(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            List<TeamMembership> memberships = teamMembershipService.getUserActiveMemberships(userId);
            List<TeamMembershipDTO> membershipDTOs = memberships.stream()
                .map(TeamMembershipDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(membershipDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets pending invitations for the current user.
     */
    @GetMapping("/my-invitations")
    public ResponseEntity<List<TeamMembershipDTO>> getMyInvitations(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            List<TeamMembership> invitations = teamMembershipService.getUserPendingInvitations(userId);
            List<TeamMembershipDTO> invitationDTOs = invitations.stream()
                .map(TeamMembershipDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(invitationDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Suspends a team member.
     */
    @PostMapping("/teams/{teamId}/members/{userId}/suspend")
    public ResponseEntity<TeamMembershipDTO> suspendMember(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long suspenderId = Long.parseLong(userDetails.getUsername());
            TeamMembership membership = teamMembershipService.suspendMember(teamId, userId, suspenderId, reason);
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
     * Reactivates a suspended team member.
     */
    @PostMapping("/teams/{teamId}/members/{userId}/reactivate")
    public ResponseEntity<TeamMembershipDTO> reactivateMember(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long reactivatorId = Long.parseLong(userDetails.getUsername());
            TeamMembership membership = teamMembershipService.reactivateMember(teamId, userId, reactivatorId);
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
     * Checks if the current user has a specific permission in a team.
     */
    @GetMapping("/teams/{teamId}/permissions/{permission}")
    public ResponseEntity<Boolean> checkPermission(
            @PathVariable Long teamId,
            @PathVariable String permission,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long userId = Long.parseLong(userDetails.getUsername());
            boolean hasPermission = teamMembershipService.hasPermission(teamId, userId, permission);
            return ResponseEntity.ok(hasPermission);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets membership details for a specific team and user.
     */
    @GetMapping("/teams/{teamId}/users/{userId}")
    public ResponseEntity<TeamMembershipDTO> getMembership(
            @PathVariable Long teamId,
            @PathVariable Long userId) {
        
        try {
            return teamMembershipService.getMembershipByTeamAndUser(teamId, userId)
                .map(membership -> ResponseEntity.ok(new TeamMembershipDTO(membership)))
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets membership statistics for a team.
     */
    @GetMapping("/teams/{teamId}/statistics")
    public ResponseEntity<Object> getTeamMembershipStatistics(@PathVariable Long teamId) {
        try {
            Object statistics = teamMembershipService.getTeamMembershipStatistics(teamId);
            return ResponseEntity.ok(statistics);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets all members of a team.
     */
    @GetMapping("/teams/{teamId}/members")
    public ResponseEntity<List<TeamMembershipDTO>> getTeamMembers(@PathVariable Long teamId) {
        try {
            List<TeamMembership> memberships = teamMembershipService.getTeamMembers(teamId);
            List<TeamMembershipDTO> membershipDTOs = memberships.stream()
                .map(TeamMembershipDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(membershipDTOs);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Removes a member from a team.
     */
    @DeleteMapping("/teams/{teamId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            Long removerId = Long.parseLong(userDetails.getUsername());
            teamMembershipService.removeMember(teamId, userId, removerId);
            return ResponseEntity.ok().build();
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
}