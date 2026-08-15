package com.raj.projectservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.raj.projectservice.model.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByProjectOwner(Long projectOwner);

    Project findIdByProjectName(String projectName);
}
