package com.deloitte.projectservice.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class IssueDto {
    private Integer id;
    private String summary;
    private String description;
    private String type;
    private String priority;
    private String status;
    private Integer project;
    private Integer assignee;
    private Integer createdBy;
    private LocalDate createdOn;
    private LocalDate lastUpdated;
    private String sprint;
    private Integer storyPoint;
    private String tags;
}
