package com.deloitte.userservice.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class IssueDto {
    private Long id;
    private String summary;
    private String description;
    private String type;
    private String priority;
    private String status;
    private Long project;
    private Long assignee;
    private Long createdBy;
    private LocalDate createdOn;
    private LocalDate lastUpdated;
    private String sprint;
    private Integer storyPoint;
    private String tags;
}