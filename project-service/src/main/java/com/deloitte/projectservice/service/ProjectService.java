package com.deloitte.projectservice.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.projectservice.client.IssueFeign;
import com.deloitte.projectservice.client.UserFeign;
import com.deloitte.projectservice.dto.ProjectDto;
import com.deloitte.projectservice.dto.ProjectUpdateDto;
import com.deloitte.projectservice.exception.AccessDeniedException;
import com.deloitte.projectservice.exception.ProjectAlreadyExistsException;
import com.deloitte.projectservice.exception.ProjectNotFoundException;
import com.deloitte.projectservice.model.Project;
import com.deloitte.projectservice.repository.ProjectRepository;

@Service
public class ProjectService implements IProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserFeign userFeign;

    @Autowired
    private IssueFeign issueFeign;

    @Override
    public Long createProject(ProjectDto projectDto, Long userId) {
        try {
            // check if user is admin/manager
            Integer userRole = userFeign.getUserRoleById(userId).getBody();

            if (userRole == null || (userRole != 0)) {
                throw new AccessDeniedException("create a project", userId);
            }

            // check if project name already exists
            if (projectRepository.findIdByProjectName(projectDto.getProjectName()) != null) {
                throw new ProjectAlreadyExistsException(projectDto.getProjectName(), true);
            }

            // need user id = owner id for project
            // save project details in project table and return project id

            Project project = new Project();
            project.setProjectName(projectDto.getProjectName());
            project.setProjectOwner(userId);
            project.setStartDate(projectDto.getStartDate());
            project.setEndDate(projectDto.getEndDate());
            project.setNotify(0);

            project = projectRepository.save(project);
            return project.getId();
        } catch (AccessDeniedException | ProjectAlreadyExistsException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while creating project: {}", projectDto.getProjectName(), e);
            throw new RuntimeException("Failed to create project", e);
        }
    }

    @Override
    public void deleteProjectById(Long id) {
        try {
            if (!projectRepository.existsById(id)) {
                throw new ProjectNotFoundException(id);
            }

            // Delete all issues associated with the project first
            issueFeign.deleteIssuesByProjectId(id);

            projectRepository.deleteById(id);
        } catch (ProjectNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while deleting project with ID: {}", id, e);
            throw new RuntimeException("Failed to delete project", e);
        }
    }

    @Override
    public List<Project> getAllProjects() {
        try {
            List<Project> projects = projectRepository.findAll();
            return projects;
        } catch (Exception e) {
            log.error("Unexpected error while fetching all projects", e);
            throw new RuntimeException("Failed to fetch projects", e);
        }
    }

    @Override
    public Project getProjectById(Long id) {
        try {
            return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        } catch (ProjectNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while fetching project by ID: {}", id, e);
            throw new RuntimeException("Failed to fetch project by ID", e);
        }
    }

    @Override
    public List<Project> getProjectsByOwnerId(Long ownerId) {
        try {
            List<Project> projects = projectRepository.findByProjectOwner(ownerId);
            return projects;
        } catch (Exception e) {
            log.error("Unexpected error while fetching projects by owner ID: {}", ownerId, e);
            throw new RuntimeException("Failed to fetch projects by owner ID", e);
        }
    }

    @Override
    public void updateProject(ProjectUpdateDto project, Long projectId, Long userId) {
        try {
            // check if user is admin/manager
            Integer userRole = userFeign.getUserRoleById(userId).getBody();

            if (userRole == null || (userRole != 0)) {
                throw new AccessDeniedException("update this project", userId);
            }
            
            Project existingProject = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

            existingProject.setProjectName(project.getProjectName());
            existingProject.setEndDate(project.getEndDate());
            existingProject.setNotifyMessage(project.getNotifyMessage());
            existingProject.setNotify(1);

            projectRepository.save(existingProject);
        } catch (AccessDeniedException | ProjectNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while updating project with ID: {}", projectId, e);
            throw new RuntimeException("Failed to update project", e);
        }
    }

    @Override
    public Long getProjectIdByName(String projectName) {
        try {
            Project project = projectRepository.findIdByProjectName(projectName);

            if (project == null) {
                throw new ProjectNotFoundException("Project not found with name: " + projectName);
            }
            
            return project.getId();
        } catch (ProjectNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while fetching project ID by name: {}", projectName, e);
            throw new RuntimeException("Failed to fetch project ID by name", e);
        }
    }
}