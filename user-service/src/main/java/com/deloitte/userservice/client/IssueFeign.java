package com.deloitte.userservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.userservice.dto.IssueDto;

// must be on same spring cloud

// before API gateway
// @FeignClient(name = "issue-service", path = "/api/issues")  // - 1

// After API gateway
@FeignClient(name = "api-gateway", path = "/api/issues")  // - 1
public interface IssueFeign {
    // call the controller routes of issue service as it is defined in controller - 2
    @GetMapping("/assignee/{assigneeId}")
    public ResponseEntity<List<IssueDto>> getIssuesByAssigneeId(@PathVariable Long assigneeId);
}