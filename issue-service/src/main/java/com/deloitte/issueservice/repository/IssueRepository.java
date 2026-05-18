package com.deloitte.issueservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.deloitte.issueservice.dto.IssueNotificationDto;
import com.deloitte.issueservice.model.Issue;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByAssignee(Long assignee);

    List<Issue> findByCreatedBy(Long createdBy);

    List<Issue> findByProject(Long project);

    @Query("SELECT i.notificationMessage as notificationMessage, i.id as issueId FROM Issue i WHERE (i.assignee = :assignee or i.createdBy = :assignee) AND i.notification = :notification")
    List<IssueNotificationDto> findUpdatedIssesByAssignee(@Param("assignee") Long assignee, @Param("notification") Integer notification);

    void deleteByProject(Long projectId);

}
