package com.raj.issueservice.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.raj.issueservice.dto.IssueNotificationDto;
import com.raj.issueservice.dto.IssueUpdateDto;
import com.raj.issueservice.exception.AccessDeniedException;
import com.raj.issueservice.exception.IssueNotFoundException;
import com.raj.issueservice.model.Issue;
import com.raj.issueservice.model.Status;
import com.raj.issueservice.repository.IssueRepository;

@Service
public class IssueService implements IIssueService {

    private static final Logger log = LoggerFactory.getLogger(IssueService.class);
    @Autowired
    private IssueRepository issueRepository;

    @Override
    public Long createNewIssue(Issue issue) {
        try {
            issue.setCreatedOn(LocalDate.now());
            issue.setLastUpdated(LocalDate.now());
            Issue newIssue = issueRepository.save(issue);
            return newIssue.getId();
        } catch (Exception e) {
            log.error("Unexpected error while creating new issue", e);
            throw new RuntimeException("Failed to create issue", e);
        }
    }

    @Override
    public List<Issue> getAllIssues() {
        try {
            return issueRepository.findAll();
        } catch (Exception e) {
            log.error("Unexpected error while fetching all issues", e);
            throw new RuntimeException("Failed to fetch issues", e);
        }
    }

    @Override
    public Issue getIssueById(Long issueId) {
        try {
            return issueRepository.findById(issueId)
                    .orElseThrow(() -> new IssueNotFoundException(issueId));
        } catch (IssueNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while fetching issue by ID: {}", issueId, e);
            throw new RuntimeException("Failed to fetch issue by ID", e);
        }
    }

    @Override
    public List<Issue> getIssuesByAssigneeId(Long assigneeId) {
        try {
            return issueRepository.findByAssignee(assigneeId);
        } catch (Exception e) {
            log.error("Unexpected error while fetching issues by assignee ID: {}", assigneeId, e);
            throw new RuntimeException("Failed to fetch issues by assignee ID", e);
        }
    }

    @Override
    public List<Issue> getIssuesByOwnerId(Long ownerId) {
        try {
            return issueRepository.findByCreatedBy(ownerId);
        } catch (Exception e) {
            log.error("Unexpected error while fetching issues by owner ID: {}", ownerId, e);
            throw new RuntimeException("Failed to fetch issues by owner ID", e);
        }
    }

    @Override
    public List<Issue> getIssuesByProjectId(Long projectId) {
        try {
            return issueRepository.findByProject(projectId);
        } catch (Exception e) {
            log.error("Unexpected error while fetching issues by project ID: {}", projectId, e);
            throw new RuntimeException("Failed to fetch issues by project ID", e);
        }
    }

    @Override
    public void updateIssue(Long issueId, IssueUpdateDto updatedIssue, Long userId) {
        try {
            Issue existingIssue = issueRepository.findById(issueId)
                    .orElseThrow(() -> new IssueNotFoundException(issueId));

            if (!userId.equals(existingIssue.getCreatedBy())) {
                throw new AccessDeniedException("update this issue", userId);
            }

            if (updatedIssue.getSummary() != null)
                existingIssue.setSummary(updatedIssue.getSummary());
            if (updatedIssue.getDescription() != null)
                existingIssue.setDescription(updatedIssue.getDescription());
            if (updatedIssue.getType() != null)
                existingIssue.setType(updatedIssue.getType());
            if (updatedIssue.getPriority() != null)
                existingIssue.setPriority(updatedIssue.getPriority());
            if (updatedIssue.getStatus() != null)
                existingIssue.setStatus(updatedIssue.getStatus());
            if (updatedIssue.getAssignee() != null)
                existingIssue.setAssignee(updatedIssue.getAssignee());
            if (updatedIssue.getSprint() != null)
                existingIssue.setSprint(updatedIssue.getSprint());
            if (updatedIssue.getStoryPoint() != null)
                existingIssue.setStoryPoint(updatedIssue.getStoryPoint());
            if (updatedIssue.getTags() != null)
                existingIssue.setTags(updatedIssue.getTags());

            existingIssue.setLastUpdated(LocalDate.now());
            existingIssue.setNotification(1);
            existingIssue.setNotificationMessage(updatedIssue.getNotificationMessage());

            issueRepository.save(existingIssue);
        } catch (IssueNotFoundException | AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while updating issue with ID: {}", issueId, e);
            throw new RuntimeException("Failed to update issue", e);
        }
    }

    @Override
    public void updateIssueStatus(Long issueId, Status status, Long userId) {
        try {
            Issue existingIssue = issueRepository.findById(issueId)
                    .orElseThrow(() -> new IssueNotFoundException(issueId));

            // Allow owner or assignee to update status
            if (!userId.equals(existingIssue.getCreatedBy()) && !userId.equals(existingIssue.getAssignee())) {
                throw new AccessDeniedException("update status of this issue", userId);
            }

            existingIssue.setStatus(status);
            existingIssue.setLastUpdated(LocalDate.now());
            existingIssue.setNotification(2);
            existingIssue.setNotificationMessage("Issue status changed to " + status);

            issueRepository.save(existingIssue);
        } catch (IssueNotFoundException | AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while updating issue status for ID: {}", issueId, e);
            throw new RuntimeException("Failed to update issue status", e);
        }
    }

    @Override
    public List<IssueNotificationDto> getUpdatedIssuesByAssigneeId(Long assigneeId, Integer notification) {
        try {
            return issueRepository.findUpdatedIssesByAssignee(assigneeId, notification);
        } catch (Exception e) {
            log.error("Unexpected error while fetching updated issues for assignee ID: {}", assigneeId, e);
            throw new RuntimeException("Failed to fetch updated issues", e);
        }
    }

    @Override
    public void markNotificationAsRead(Long issueId) {
        try {
            Issue issue = issueRepository.findById(issueId)
                    .orElseThrow(() -> new IssueNotFoundException(issueId));

            issue.setNotification(0);
            issue.setNotificationMessage("");
            issueRepository.save(issue);
        } catch (IssueNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while marking notification as read for issue ID: {}", issueId, e);
            throw new RuntimeException("Failed to mark notification as read", e);
        }
    }

    @Override
    @Transactional
    public void deleteIssuesByProjectId(Long projectId) {
        try {
            issueRepository.deleteByProject(projectId);
        } catch (Exception e) {
            log.error("Unexpected error while deleting issues for project ID: {}", projectId, e);
            throw new RuntimeException("Failed to delete issues by project ID", e);
        }
    }

}
