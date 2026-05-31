package com.deloitte.projectservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.projectservice.dto.IssueDto;

// must be on same spring cloud

// before API gateway
// @FeignClient(name = "issue-service", path = "/api/issues")  // - 1

// After API gateway
// @FeignClient(name = "api-gateway", path = "/api/issues")  // - 1

// After API gateway with multiple feign client
@FeignClient(name = "api-gateway", contextId = "issueFeignClient", path = "/api/issues")
public interface IssueFeign {
    // call the controller routes of issue service as it is defined in controller - 2
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<IssueDto>> getIssuesByProjectId(@PathVariable Long projectId);

    @DeleteMapping("/project/{projectId}")
    public ResponseEntity<String> deleteIssuesByProjectId(@PathVariable Long projectId);
}

// when we create two feign client with same name we need contextId to differentitate them