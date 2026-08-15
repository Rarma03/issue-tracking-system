package com.raj.issueservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.raj.issueservice.client.UserFeign;
import com.raj.issueservice.dto.IssueCreateDto;
import com.raj.issueservice.dto.IssueNotificationDto;
import com.raj.issueservice.dto.IssueUpdateDto;
import com.raj.issueservice.exception.AccessDeniedException;
import com.raj.issueservice.model.Issue;
import com.raj.issueservice.model.Status;
import com.raj.issueservice.service.IIssueService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/issues")
@Tag(name = "Issue", description = "APIs for managing issues")
public class IssueController {
    @Autowired
    private IIssueService issueService;

    @Autowired
    UserFeign userFeign;

    @Operation(summary = "Create a new issue", description = "Creates a new issue and returns the generated issue ID")
    @PostMapping("/create-issue")
    public ResponseEntity<?> createIssue(@Valid @RequestBody IssueCreateDto issueDto, @RequestParam Long userId) {

        Integer isUserAuthorized = userFeign.getUserRoleById(userId).getBody();

        if (isUserAuthorized == null || isUserAuthorized != 0) {
            throw new AccessDeniedException("create an issue", userId);
        }

        // Convert DTO to Entity
        Issue issue = new Issue();
        issue.setSummary(issueDto.getSummary());
        issue.setDescription(issueDto.getDescription());
        issue.setType(issueDto.getType());
        issue.setPriority(issueDto.getPriority());
        issue.setStatus(issueDto.getStatus() != null ? issueDto.getStatus() : Status.TODO); // default to TODO if not
                                                                                            // provided
        issue.setProject(issueDto.getProject());
        issue.setAssignee(issueDto.getAssignee());
        issue.setCreatedBy(userId);
        issue.setSprint(issueDto.getSprint());
        issue.setStoryPoint(issueDto.getStoryPoint());
        issue.setTags(issueDto.getTags());

        Long issueId = issueService.createNewIssue(issue);

        return ResponseEntity.status(HttpStatus.CREATED).body("Issue created successfully with ID: " + issueId);
    }

    @Operation(summary = "Get issue by ID", description = "Retrieves a specific issue by its ID")
    @GetMapping("/{issueId}")
    public ResponseEntity<Issue> getIssueById(@PathVariable Long issueId) {
        Issue issue = issueService.getIssueById(issueId);
        return ResponseEntity.ok(issue);
    }

    @Operation(summary = "Update an issue", description = "Updates an existing issue with the provided data")
    @PutMapping("/update-issue/{issueId}")
    public ResponseEntity<?> updateIssue(@PathVariable Long issueId, @Valid @RequestBody IssueUpdateDto issueUpdateDto,
            @RequestParam Long userId) {

        Integer isUserAuthorized = userFeign.getUserRoleById(userId).getBody();

        if (isUserAuthorized == null || isUserAuthorized != 0) {
            throw new AccessDeniedException("update an issue", userId);
        }

        issueService.updateIssue(issueId, issueUpdateDto, userId);
        return ResponseEntity.ok("Issue with ID: " + issueId + " updated successfully");
    }

    @Operation(summary = "Get all issues", description = "Retrieves all issues in the system")
    @GetMapping("/all-issue/{userId}")
    public ResponseEntity<?> getAllIssues(@PathVariable Long userId) {

        // Integer isUserAuthorized;

        try {
            int id = userFeign.getUserRoleById(userId).getBody();
            if (id != 0) {
                throw new AccessDeniedException("view all issues", userId);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Wrong User ID or User is not authorized to view issues");
        }

        List<Issue> issues = issueService.getAllIssues();
        return ResponseEntity.ok(issues); // Returns empty list [] if no issues
    }

    @Operation(summary = "Get issues by project ID", description = "Retrieves all issues for a specific project")
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Issue>> getIssuesByProjectId(@PathVariable Long projectId) {
        List<Issue> issues = issueService.getIssuesByProjectId(projectId);
        return ResponseEntity.ok(issues); // Returns empty list [] if no issues
    }

    @Operation(summary = "Get issues by owner ID", description = "Retrieves all issues created by a specific user")
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Issue>> getIssuesByOwnerId(@PathVariable Long ownerId) {
        List<Issue> issues = issueService.getIssuesByOwnerId(ownerId);
        return ResponseEntity.ok(issues); // Returns empty list [] if no issues
    }

    @Operation(summary = "Get issues by assignee ID", description = "Retrieves all issues assigned to a specific user")
    @GetMapping("/assignee/{assigneeId}")
    public ResponseEntity<List<Issue>> getIssuesByAssigneeId(@PathVariable Long assigneeId) {
        List<Issue> issues = issueService.getIssuesByAssigneeId(assigneeId);
        return ResponseEntity.ok(issues); // Returns empty list [] if no issues
    }

    @Operation(summary = "Update issue status", description = "Updates the status of an existing issue (owner or assignee can update)")
    @PatchMapping("/update-status/{issueId}")
    public ResponseEntity<?> updateIssueStatus(
            @PathVariable Long issueId,
            @RequestParam Status status,
            @RequestParam Long userId) {
        issueService.updateIssueStatus(issueId, status, userId);
        return ResponseEntity.ok("Issue status updated to " + status);
    }

    @Operation(summary = "Get notifications for assignee", description = "Retrieves updated issues assigned to a user")
    @GetMapping("/notifications/{userId}")
    public ResponseEntity<List<IssueNotificationDto>> getNotifications(@PathVariable Long userId,
            @RequestParam Integer notification) {
        List<IssueNotificationDto> notifications = issueService.getUpdatedIssuesByAssigneeId(userId, notification);
        return ResponseEntity.ok(notifications);
    }

    @Operation(summary = "Mark notification as read", description = "Marks a specific issue notification as read")
    @PatchMapping("/mark-read/{issueId}")
    public ResponseEntity<String> markNotificationAsRead(@PathVariable Long issueId) {
        issueService.markNotificationAsRead(issueId);
        return ResponseEntity.ok("Notification marked as read");
    }

    @Operation(summary = "Delete issues by project ID", description = "Deletes all issues associated with a specific project")
    @DeleteMapping("/project/{projectId}")
    public ResponseEntity<String> deleteIssuesByProjectId(@PathVariable Long projectId) {
        issueService.deleteIssuesByProjectId(projectId);
        return ResponseEntity.ok("All issues for project " + projectId + " deleted successfully");
    }

}