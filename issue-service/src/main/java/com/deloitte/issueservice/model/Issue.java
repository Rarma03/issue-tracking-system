package com.deloitte.issueservice.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "issue")
public class Issue {

    @Id
    @TableGenerator(name = "issue_gen", initialValue = 10000, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "issue_gen")
    @Column(name = "issue_id")
    private Long id;

    @Column(name = "summary")
    private String summary;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private IssueType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority")
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    @Column(name = "project_id")
    private Long project;

    @Column(name = "assignee_id")
    private Long assignee;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_on")
    private LocalDate createdOn;

    @Column(name = "last_updated")
    private LocalDate lastUpdated;

    @Column(name = "sprint")
    private String sprint;

    @Column(name = "story_point")
    private Integer storyPoint;

    @Column(name = "tags")
    private String tags;

    private Integer notification = 0;   // 0 - no update, 1 - some update has done
    private String notificationMessage = "";
}
