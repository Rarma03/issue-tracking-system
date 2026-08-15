package com.raj.projectservice.service;

import java.util.List;

import com.raj.projectservice.dto.ProjectDto;
import com.raj.projectservice.dto.ProjectUpdateDto;
import com.raj.projectservice.model.Project;

public interface IProjectService {
    Long createProject(ProjectDto projectDto, Long userId);

    Project getProjectById(Long id);

    void updateProject(ProjectUpdateDto project, Long projectId, Long userId);

    void deleteProjectById(Long id);

    List<Project> getAllProjects();

    List<Project> getProjectsByOwnerId(Long ownerId);

    Long getProjectIdByName(String projectName);
}
