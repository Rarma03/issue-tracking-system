package com.deloitte.projectservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.projectservice.client.IssueFeign;
import com.deloitte.projectservice.dto.IssueDto;
import com.deloitte.projectservice.dto.ProjectDto;
import com.deloitte.projectservice.dto.ProjectUpdateDto;
import com.deloitte.projectservice.model.Project;
import com.deloitte.projectservice.service.IProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/projects")
@Tag(name = "Project", description = "Project management APIs")
public class ProjectController {

    @Autowired
    private IProjectService projectService;

    @Autowired
    private IssueFeign issueFeign;

    @Operation(summary = "Get project by ID", description = "Retrieves a project by its unique identifier")
    @GetMapping("/{projectId}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long projectId) {
        Project project = projectService.getProjectById(projectId);
        return ResponseEntity.ok(project);
    }
    
    @Operation(summary = "Update project", description = "Updates an existing project by ID")
    @PutMapping("/{projectId}")
    public ResponseEntity<String> updateProject(@Valid @RequestBody ProjectUpdateDto project, @PathVariable Long projectId, @RequestParam Long userId) {
        projectService.updateProject(project, projectId, userId);
        return ResponseEntity.ok("Project updated successfully");
    }

    @Operation(summary = "Delete project", description = "Deletes a project by its ID")
    @DeleteMapping("/{projectId}")
    public ResponseEntity<String> deleteProject(@PathVariable Long projectId) {
        projectService.deleteProjectById(projectId);
        return ResponseEntity.ok("Project deleted successfully");
    }

    @Operation(summary = "Create project", description = "Creates a new project for a user")
    @PostMapping("/create")
    public ResponseEntity<String> createProject(@Valid @RequestBody ProjectDto projectDto, @RequestParam Long userId) {
        Long projectId = projectService.createProject(projectDto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body("Project created successfully with id " + projectId);
    }

    @Operation(summary = "Get all projects", description = "Retrieves a list of all projects")
    @GetMapping("/all-projects")
    public ResponseEntity<List<Project>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }

    @Operation(summary = "Get issues by project ID", description = "Retrieves all issues for a specific project")
    @GetMapping("/{projectId}/issues")
    public ResponseEntity<List<IssueDto>> getIssuesByProjectId(@PathVariable Long projectId) {
        // Verify project exists first (throws ProjectNotFoundException if not found)
        projectService.getProjectById(projectId);

        List<IssueDto> issues = issueFeign.getIssuesByProjectId(projectId).getBody();
        return ResponseEntity.ok(issues);
    }

    @Operation(summary = "Get issues by project name", description = "Retrieves all issues for a project by name")
    @GetMapping("/projectName/{projectName}/issues")
    public ResponseEntity<List<IssueDto>> getIssuesByProjectName(@PathVariable String projectName) {
        Long projectId = projectService.getProjectIdByName(projectName);
        List<IssueDto> issues = issueFeign.getIssuesByProjectId(projectId).getBody();
        return ResponseEntity.ok(issues);
    }

    @Operation(summary = "Get projects by owner ID", description = "Retrieves all projects owned by a specific user")
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Project>> getProjectsByOwnerId(@PathVariable Long ownerId) {
        List<Project> projects = projectService.getProjectsByOwnerId(ownerId);
        return ResponseEntity.ok(projects);
    }
}