package com.deloitte.projectservice.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.TableGenerator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Entity
public class Project {

    @Id
    @TableGenerator(name = "project_gen", initialValue = 1000, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "project_gen")
    @Column(name = "id")
    private Long id;

    @Column(name = "project_name", nullable = false, unique = true)
    private String projectName;

    @Column(name = "project_owner", nullable = false)
    private Long projectOwner;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "notification", nullable = true)
    private Integer notify;     // 1 - notify, 0 - do not notify

    @Column(name = "notification_message", nullable = true)
    private String notifyMessage = "Project Details Have Been Updated. Please Check.";
}