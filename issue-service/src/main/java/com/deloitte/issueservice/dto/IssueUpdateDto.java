package com.deloitte.issueservice.dto;

import com.deloitte.issueservice.model.IssueType;
import com.deloitte.issueservice.model.Priority;
import com.deloitte.issueservice.model.Status;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class IssueUpdateDto {

    @Size(min = 5, max = 255, message = "Summary must be 5-255 characters")
    private String summary;

    @Size(max = 5000, message = "Description must be less than 5000 characters")
    private String description;

    private IssueType type;

    private Priority priority;

    private Status status;

    @Positive(message = "Assignee ID must be a positive number")
    private Long assignee;

    @Size(max = 50, message = "Sprint name must be less than 50 characters")
    private String sprint;

    @Positive(message = "Story points must be a positive number")
    private Integer storyPoint;

    @Size(max = 500, message = "Tags must be less than 500 characters")
    private String tags;

    private Integer notification = 1;   // 0 - no update, 1 - some update has done
    private String notificationMessage = "This issue has been updated.";
}