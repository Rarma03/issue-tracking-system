package com.raj.issueservice.service;

import java.util.List;

import com.raj.issueservice.dto.IssueNotificationDto;
import com.raj.issueservice.dto.IssueUpdateDto;
import com.raj.issueservice.model.Issue;
import com.raj.issueservice.model.Status;

public interface IIssueService {
    Long createNewIssue(Issue issue);

    Issue getIssueById(Long issueId);

    void updateIssue(Long issueId, IssueUpdateDto updatedIssue, Long userId);

    void updateIssueStatus(Long issueId, Status status, Long userId);

    List<Issue> getAllIssues();

    List<Issue> getIssuesByProjectId(Long projectId);

    List<Issue> getIssuesByOwnerId(Long ownerId);

    List<Issue> getIssuesByAssigneeId(Long assigneeId);

    List<IssueNotificationDto> getUpdatedIssuesByAssigneeId(Long assigneeId, Integer notification);

    void markNotificationAsRead(Long issueId);

    void deleteIssuesByProjectId(Long projectId);
}
