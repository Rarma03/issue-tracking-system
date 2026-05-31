package com.deloitte.projectservice.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProjectUpdateDto {
    
    @Size(min = 3, max = 100, message = "Project name must be 3-100 characters")
    private String projectName;

    @Size(max = 500, message = "Notification message must be less than 500 characters")
    private String notifyMessage;

    @FutureOrPresent(message = "End date must be today or in the future")
    private LocalDate endDate;
}
