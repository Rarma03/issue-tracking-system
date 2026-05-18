package com.deloitte.issueservice.service;

import java.util.List;

import com.deloitte.issueservice.dto.IssueNotificationDto;
import com.deloitte.issueservice.dto.IssueUpdateDto;
import com.deloitte.issueservice.model.Issue;
import com.deloitte.issueservice.model.Status;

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
